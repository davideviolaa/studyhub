package it.studyhub.boundary.view.cli;

import it.studyhub.app.AppContext;
import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.CheckInBean;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.GestioneAuleView;
import it.studyhub.controller.GestisciAuleController;
import it.studyhub.controller.InviaComunicazioniController;
import it.studyhub.controller.MonitoraPrenotazioniController;
import it.studyhub.controller.ValidaCheckInController;
import it.studyhub.exception.StudyHubException;
import it.studyhub.observer.EventoPrenotazione;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione CLI di {@link GestioneAuleView} per tutte le operazioni
 * dell'area Gestore: Aule Studio, Monitoraggio, Check-In e Comunicazioni (VOPC 08-11).
 */
public class CliGestioneAuleView implements GestioneAuleView {

    private static final String PROMPT_CODICE_AULA = "Codice aula: ";

    private final CliIo io;
    private final GestisciAuleController auleController;
    private final MonitoraPrenotazioniController monitoraController;
    private final ValidaCheckInController checkInController;
    private final InviaComunicazioniController comunicazioniController;

    public CliGestioneAuleView(CliIo io) {
        this.io = Objects.requireNonNull(io, "CliIo non puo' essere null");
        this.auleController = new GestisciAuleController();
        this.monitoraController = new MonitoraPrenotazioniController();
        this.checkInController = new ValidaCheckInController();
        this.comunicazioniController = new InviaComunicazioniController(
                AppContext.getInstance().getEmailBoundary());
    }

    @Override
    public void display() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione == null) {
            showError("Sessione gestore non attiva.");
            return;
        }
        String sid = sessione.sessionId();
        boolean attiva = true;
        while (attiva && !io.isEof()) {
            io.println();
            io.println("--- AREA GESTORE (" + sessione.email() + ") ---");
            io.println("1. Visualizza Aule Gestite");
            io.println("2. Crea Nuova Aula Studio");
            io.println("3. Configura Postazione / Fascia / Servizio Extra / Disattiva");
            io.println("4. Monitora Prenotazioni di una Sede");
            io.println("5. Valida Check-In Studente");
            io.println("6. Invia Comunicazione Globale / di Sede");
            io.println("0. Logout");
            String scelta = io.readLine("Scelta > ");
            switch (scelta) {
                case "1" -> caricaAuleGestite(sid);
                case "2" -> creaNuovaAula(sid);
                case "3" -> gestisciConfigurazioneAula(sid);
                case "4" -> monitoraSede(sid);
                case "5" -> validaCheckIn(sid);
                case "6" -> inviaComunicazione(sid);
                case "0", "" -> attiva = false;
                default -> showError("Opzione non valida.");
            }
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
    public void mostraAuleGestite(List<AulaStudioBean> aule) {
        io.println("--- AULE GESTITE ---");
        if (aule.isEmpty()) {
            io.println("  (nessuna aula associata)");
            return;
        }
        for (AulaStudioBean a : aule) {
            io.println("  " + a.getCodiceAula() + " | " + a.getNome() + " | " + a.getIndirizzo()
                    + " | Capienza: " + a.getCapienzaMassima()
                    + " | EUR " + String.format(Locale.ROOT, "%.2f", a.getTariffaOraria()) + "/h"
                    + " | Attiva: " + a.isAttiva());
        }
    }

    @Override
    public void mostraEsitoOperazione(boolean esito, String messaggio) {
        io.println((esito ? "[OK] " : "[ERRORE] ") + messaggio);
    }

    private void caricaAuleGestite(String sid) {
        try {
            mostraAuleGestite(auleController.recuperaAuleGestite(sid));
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void creaNuovaAula(String sid) {
        AulaStudioBean bean = new AulaStudioBean();
        bean.setCodiceAula(io.readLine(PROMPT_CODICE_AULA));
        bean.setNome(io.readLine("Nome aula: "));
        bean.setIndirizzo(io.readLine("Indirizzo: "));
        bean.setCapienzaMassima(io.readInt("Capienza massima: ", 0));
        bean.setTariffaOraria(io.readDouble("Tariffa oraria (EUR): ", -1.0));
        try {
            AulaStudioBean creata = auleController.creaAulaStudio(sid, bean);
            mostraEsitoOperazione(true, "Aula creata: " + creata.getCodiceAula());
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
        }
    }

    private void gestisciConfigurazioneAula(String sid) {
        String codiceAula = io.readLine(PROMPT_CODICE_AULA);
        io.println("1. Aggiungi/Aggiorna Postazione | 2. Aggiungi Fascia Oraria | 3. Aggiungi Servizio Extra | 4. Disattiva Aula");
        String azione = io.readLine("Azione > ");
        try {
            switch (azione) {
                case "1" -> configuraPostazione(sid, codiceAula);
                case "2" -> configuraFascia(sid, codiceAula);
                case "3" -> configuraServizio(sid, codiceAula);
                case "4" -> {
                    auleController.disattivaAulaStudio(sid, codiceAula);
                    mostraEsitoOperazione(true, "Aula " + codiceAula + " disattivata.");
                }
                default -> showError("Azione non valida.");
            }
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
        }
    }

    private void configuraPostazione(String sid, String codiceAula) throws StudyHubException {
        String codice = io.readLine("Codice postazione: ");
        String zona = io.readLine("Zona: ");
        String dotazione = io.readLine("Dotazione base: ");
        String stato = io.readLine("Stato (DISPONIBILE/MANUTENZIONE/DISABILITATA): ");
        auleController.aggiungiOAggiornaPostazione(sid, codiceAula, new PostazioneBean(codice, zona, dotazione, stato));
        mostraEsitoOperazione(true, "Postazione " + codice + " configurata.");
    }

    private void configuraFascia(String sid, String codiceAula) throws StudyHubException {
        try {
            LocalTime inizio = LocalTime.parse(io.readLine("Ora inizio (HH:mm): "));
            LocalTime fine = LocalTime.parse(io.readLine("Ora fine (HH:mm): "));
            double coeff = io.readDouble("Coefficiente tariffa (es. 1.0): ", 1.0);
            auleController.aggiungiOAggiornaFasciaOraria(sid, codiceAula, new FasciaOrariaBean(inizio, fine, coeff));
            mostraEsitoOperazione(true, "Fascia oraria configurata.");
        } catch (DateTimeParseException _) {
            showError("Formato orario non valido.");
        }
    }

    private void configuraServizio(String sid, String codiceAula) throws StudyHubException {
        String codice = io.readLine("Codice servizio: ");
        String nome = io.readLine("Nome servizio: ");
        String desc = io.readLine("Descrizione: ");
        double costo = io.readDouble("Costo unitario (EUR): ", -1.0);
        String tipo = io.readLine("Tipo tariffa (FISSA/ORARIA): ");
        auleController.aggiungiOAggiornaServizioExtra(
                sid, codiceAula, new ServizioExtraBean(codice, nome, desc, costo, tipo, true));
        mostraEsitoOperazione(true, "Servizio extra " + codice + " configurato.");
    }

    private void monitoraSede(String sid) {
        String codiceAula = io.readLine(PROMPT_CODICE_AULA);
        try {
            List<DettaglioPrenotazioneBean> lista = monitoraController.recuperaPrenotazioniPerSede(sid, codiceAula);
            io.println("--- PRENOTAZIONI CRONOLOGICHE (" + codiceAula + ") ---");
            if (lista.isEmpty()) {
                io.println("  (nessuna prenotazione)");
            } else {
                for (DettaglioPrenotazioneBean d : lista) {
                    io.println("  " + d.getCodiceUnivoco() + " | " + d.getNominativoStudente()
                            + " | Posto " + d.getCodicePostazione() + " | "
                            + d.getDataSessione() + " " + d.getFasciaOraria() + " | " + d.getStato());
                }
            }
            List<EventoPrenotazione> eventi = AppContext.getInstance().getGestoreMonitorObserver().getEventiRicevuti();
            io.println("Notifiche eventi recenti: " + eventi.size());
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void validaCheckIn(String sid) {
        String codice = io.readLine("Codice prenotazione Check-In: ");
        try {
            CheckInBean esito = checkInController.verificaEValidaCheckIn(sid, codice);
            mostraEsitoOperazione(esito.accessoValidato(),
                    "Check-in validato per " + esito.nominativoStudente()
                            + " (Postazione " + esito.codicePostazione() + ")");
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
        }
    }

    private void inviaComunicazione(String sid) {
        String codiceAula = io.readLine("Codice aula (invio per tutte le sedi): ");
        String tipologia = io.readLine("Tipologia avviso (AVVISO/INFO/URGENZA): ");
        String oggetto = io.readLine("Oggetto: ");
        String testo = io.readLine("Testo messaggio: ");
        ComunicazioneBean bean = new ComunicazioneBean(
                codiceAula.isBlank() ? null : codiceAula, oggetto, testo, tipologia);
        try {
            int destinatari = comunicazioniController.pubblicaEInviaComunicazione(sid, bean);
            mostraEsitoOperazione(true, "Comunicazione pubblicata e inviata a " + destinatari + " studenti.");
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
        }
    }
}
