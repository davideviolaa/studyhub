package it.studyhub.boundary.view.cli;

import it.studyhub.app.AppContext;
import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.PrenotazioneView;
import it.studyhub.controller.ApplicaCodiceScontoController;
import it.studyhub.controller.PrenotaPostazioneController;
import it.studyhub.controller.RichiediServiziExtraController;
import it.studyhub.exception.StudyHubException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione CLI di {@link PrenotazioneView} per il flusso completo
 * Prenota Postazione + Servizi Extra + Codice Sconto (VOPC 03, 04, 05).
 */
public class CliPrenotazioneView implements PrenotazioneView {

    private static final String FORMATO_EURO = "%.2f";

    private final CliIo io;
    private final PrenotaPostazioneController prenotaController;
    private final RichiediServiziExtraController serviziController;
    private final ApplicaCodiceScontoController scontoController;

    public CliPrenotazioneView(CliIo io) {
        this.io = Objects.requireNonNull(io, "CliIo non puo' essere null");
        this.prenotaController = new PrenotaPostazioneController(
                AppContext.getInstance().getPagamentoBoundary());
        this.serviziController = new RichiediServiziExtraController();
        this.scontoController = new ApplicaCodiceScontoController();
    }

    @Override
    public void display() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione == null) {
            showError("Sessione non attiva.");
            return;
        }
        String sid = sessione.sessionId();
        try {
            List<AulaStudioBean> aule = prenotaController.recuperaAuleDisponibili(sid);
            mostraAuleDisponibili(aule);
            if (aule.isEmpty()) {
                return;
            }
            PrenotazioneBean richiesta = leggiParametriSessione();
            if (richiesta == null) {
                return;
            }
            PrenotazioneBean bozza = prenotaController.verificaDisponibilitaEPreparaRiepilogo(sid, richiesta);
            mostraRiepilogoProvvisorio(bozza);
            gestisciPersonalizzazioneEConferma(sid, bozza);
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
        }
    }

    @Override
    public void close() {
        // Nessuna risorsa dedicata da rilasciare nella vista CLI
    }

    @Override
    public void showError(String message) {
        io.println("[ERRORE] " + message);
    }

    @Override
    public void mostraAuleDisponibili(List<AulaStudioBean> aule) {
        io.println();
        io.println("--- AULE STUDIO DISPONIBILI ---");
        for (AulaStudioBean aula : aule) {
            String fasce = formattaFasce(aula.getFasceOrarie());
            io.println(aula.getCodiceAula() + " | " + aula.getNome() + " (" + aula.getIndirizzo() + ") - EUR "
                    + String.format(Locale.ROOT, FORMATO_EURO, aula.getTariffaOraria()) + "/h | Fasce: " + fasce);
        }
    }

    @Override
    public void mostraRiepilogoProvvisorio(PrenotazioneBean prenotazione) {
        io.println();
        io.println("--- RIEPILOGO PROVVISORIO (" + prenotazione.getIdBozza() + ") ---");
        io.println("Aula: " + prenotazione.getCodiceAula()
                + " | Postazione: " + prenotazione.getCodicePostazione());
        io.println("Data: " + prenotazione.getDataSessione()
                + " | Fascia: " + prenotazione.getOraInizio() + " - " + prenotazione.getOraFine());
        io.println("Servizi extra: " + prenotazione.getServiziExtraSelezionati());
        if (prenotazione.getCodiceScontoApplicato() != null) {
            io.println("Codice sconto applicato: " + prenotazione.getCodiceScontoApplicato());
        }
        io.println("TOTALE PROVVISORIO: EUR "
                + String.format(Locale.ROOT, FORMATO_EURO, prenotazione.getImportoTotale()));
    }

    @Override
    public void mostraConfermaPrenotazione(PrenotazioneBean prenotazione) {
        io.println();
        io.println("[OK] PRENOTAZIONE CONFERMATA!");
        io.println("Codice Univoco Check-In: " + prenotazione.getCodiceUnivoco());
        io.println("Aula: " + prenotazione.getCodiceAula()
                + " | Postazione: " + prenotazione.getCodicePostazione()
                + " | Totale pagato: EUR "
                + String.format(Locale.ROOT, FORMATO_EURO, prenotazione.getImportoTotale()));
    }

    @Override
    public void comunicaAvvisoEmailAccodata(String messaggio) {
        io.println("[AVVISO EMAIL] " + messaggio);
    }

    @Override
    public void comunicaErroreOIndisponibilita(String motivo) {
        showError(motivo);
    }

    private PrenotazioneBean leggiParametriSessione() {
        String codiceAula = io.readLine("Codice aula (invio per annullare): ");
        if (codiceAula.isBlank()) {
            return null;
        }
        String rawData = io.readLine("Data sessione (YYYY-MM-DD): ");
        String rawInizio = io.readLine("Ora inizio (HH:mm): ");
        String rawFine = io.readLine("Ora fine (HH:mm): ");
        try {
            PrenotazioneBean bean = new PrenotazioneBean();
            bean.setCodiceAula(codiceAula);
            bean.setDataSessione(LocalDate.parse(rawData));
            bean.setOraInizio(LocalTime.parse(rawInizio));
            bean.setOraFine(LocalTime.parse(rawFine));
            return bean;
        } catch (DateTimeParseException _) {
            showError("Formato data o orario non valido.");
            return null;
        }
    }

    private void gestisciPersonalizzazioneEConferma(String sid, PrenotazioneBean bozzaIniziale) {
        PrenotazioneBean corrente = bozzaIniziale;
        boolean inCorso = true;
        while (inCorso && !io.isEof()) {
            io.println("1. Aggiungi/Modifica Servizi Extra");
            io.println("2. Applica Codice Sconto");
            io.println("3. Procedi al Pagamento e Conferma");
            io.println("0. Annulla Procedura");
            String scelta = io.readLine("Scelta > ");
            switch (scelta) {
                case "1" -> corrente = gestisciServiziExtra(sid, corrente);
                case "2" -> corrente = gestisciCodiceSconto(sid, corrente);
                case "3" -> inCorso = !eseguiPagamentoEConferma(sid, corrente);
                case "0", "" -> {
                    annullaBozzaSilenziosamente(sid);
                    inCorso = false;
                }
                default -> showError("Opzione non valida.");
            }
        }
    }

    private PrenotazioneBean gestisciServiziExtra(String sid, PrenotazioneBean corrente) {
        try {
            List<ServizioExtraBean> catalogo = serviziController.recuperaServiziDisponibili(
                    sid, corrente.getCodiceAula());
            io.println("--- SERVIZI EXTRA DISPONIBILI ---");
            for (ServizioExtraBean s : catalogo) {
                io.println(s.codiceServizio() + " | " + s.nome() + " (EUR "
                        + String.format(Locale.ROOT, FORMATO_EURO, s.costoUnitario())
                        + " " + s.tipoTariffa() + ")");
            }
            String input = io.readLine("Codici servizi separati da virgola (vuoto per nessuno): ");
            List<String> selezionati = parseCodiciCsv(input);
            PrenotazioneBean aggiornata = serviziController.aggiungiServiziAPrenotazione(sid, selezionati);
            mostraRiepilogoProvvisorio(aggiornata);
            return aggiornata;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return corrente;
        }
    }

    private PrenotazioneBean gestisciCodiceSconto(String sid, PrenotazioneBean corrente) {
        String codice = io.readLine("Inserisci codice sconto: ");
        try {
            PrenotazioneBean aggiornata = scontoController.validaEApplicaCodice(sid, codice);
            mostraRiepilogoProvvisorio(aggiornata);
            return aggiornata;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return corrente;
        }
    }

    private boolean eseguiPagamentoEConferma(String sid, PrenotazioneBean corrente) {
        PagamentoBean pagamento = null;
        if (corrente.getImportoTotale() > 0.0) {
            pagamento = leggiDatiPagamento(corrente);
            if (pagamento == null) {
                return false;
            }
        }
        try {
            PrenotazioneBean confermata = prenotaController.finalizzaPrenotazione(sid, pagamento);
            mostraConfermaPrenotazione(confermata);
            if (AppContext.getInstance().getEmailObserver().isUltimaNotificaAccodata()) {
                comunicaAvvisoEmailAccodata(
                        "Servizio email temporaneamente non disponibile: notifica accodata per l'invio.");
            }
            return true;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return false;
        }
    }

    private PagamentoBean leggiDatiPagamento(PrenotazioneBean corrente) {
        io.println("Metodo di pagamento: 1. Carta di Credito / Debito | 2. PayPal");
        String scelta = io.readLine("Scelta metodo (1/2): ");
        if ("2".equals(scelta) || "PAYPAL".equalsIgnoreCase(scelta)) {
            String emailPayPal = io.readLine("Email account PayPal: ");
            if (emailPayPal.isBlank() || !emailPayPal.contains("@")) {
                showError("Email PayPal non valida.");
                return null;
            }
            return new PagamentoBean(corrente.getIdBozza(), corrente.getImportoTotale(),
                    "PayPal", "PP-" + emailPayPal);
        }
        String intestatario = io.readLine("Intestatario carta: ");
        String numeroCarta = io.readLine("Numero carta (16 cifre): ");
        String scadenza = io.readLine("Scadenza (MM/AA): ");
        String cvc = io.readLine("CVC (3 cifre): ");
        if (intestatario.isBlank() || numeroCarta.length() < 12 || scadenza.isBlank() || cvc.length() < 3) {
            showError("Dati della carta incompleti o non validi.");
            return null;
        }
        String ultimeQuattro = numeroCarta.substring(numeroCarta.length() - 4);
        return new PagamentoBean(corrente.getIdBozza(), corrente.getImportoTotale(),
                "Carta di Credito / Debito", "CARD-****" + ultimeQuattro);
    }

    private void annullaBozzaSilenziosamente(String sid) {
        try {
            prenotaController.annullaProcedura(sid);
            io.println("[INFO] Procedura di prenotazione annullata.");
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private static List<String> parseCodiciCsv(String input) {
        List<String> result = new ArrayList<>();
        if (input == null || input.isBlank()) {
            return result;
        }
        for (String token : input.split(",")) {
            if (!token.isBlank()) {
                result.add(token.trim());
            }
        }
        return result;
    }

    private static String formattaFasce(List<FasciaOrariaBean> fasce) {
        if (fasce.isEmpty()) {
            return "Nessuna";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fasce.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(fasce.get(i).oraInizio()).append("-").append(fasce.get(i).oraFine());
        }
        return sb.toString();
    }
}
