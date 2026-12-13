package it.studyhub.boundary.view.cli;

import it.studyhub.app.AppContext;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.RecensioneBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.GestionePrenotazioniView;
import it.studyhub.controller.GestisciPrenotazioniController;
import it.studyhub.controller.InserisciRecensioneController;
import it.studyhub.exception.StudyHubException;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione CLI di {@link GestionePrenotazioniView} per consultazione,
 * dettaglio codice, cancellazione e recensioni lato Studente (VOPC 06 e VOPC 07).
 */
public class CliGestionePrenotazioniView implements GestionePrenotazioniView {

    private final CliIo io;
    private final GestisciPrenotazioniController gestisciController;
    private final InserisciRecensioneController recensioneController;

    public CliGestionePrenotazioniView(CliIo io) {
        this.io = Objects.requireNonNull(io, "CliIo non puo' essere null");
        this.gestisciController = new GestisciPrenotazioniController(
                AppContext.getInstance().getPagamentoBoundary());
        this.recensioneController = new InserisciRecensioneController();
    }

    @Override
    public void display() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione == null) {
            showError("Sessione non attiva.");
            return;
        }
        String sid = sessione.sessionId();
        boolean attiva = true;
        while (attiva && !io.isEof()) {
            io.println();
            io.println("--- LE MIE PRENOTAZIONI E RECENSIONI ---");
            io.println("1. Visualizza Attive e Storico");
            io.println("2. Dettaglio Prenotazione / Codice Check-In");
            io.println("3. Cancella Prenotazione");
            io.println("4. Inserisci Recensione (sessione completata)");
            io.println("5. Leggi Recensioni di un'Aula");
            io.println("0. Torna al Menu");
            String scelta = io.readLine("Scelta > ");
            switch (scelta) {
                case "1" -> caricaEMostraElenco(sid);
                case "2" -> caricaDettaglio(sid);
                case "3" -> eseguiCancellazione(sid);
                case "4" -> eseguiRecensione(sid);
                case "5" -> mostraRecensioniAula(sid);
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
    public void mostraElencoPrenotazioni(List<DettaglioPrenotazioneBean> attive,
                                         List<DettaglioPrenotazioneBean> storico) {
        io.println("--- PRENOTAZIONI ATTIVE ---");
        stampaLista(attive);
        io.println("--- STORICO PRENOTAZIONI ---");
        stampaLista(storico);
    }

    @Override
    public void mostraDettaglioECodice(DettaglioPrenotazioneBean dettaglio) {
        io.println("Codice Check-In: " + dettaglio.getCodiceUnivoco()
                + " | Aula: " + dettaglio.getNomeAula() + " (" + dettaglio.getIndirizzoAula() + ")"
                + " | Postazione: " + dettaglio.getCodicePostazione()
                + " | " + dettaglio.getDataSessione() + " " + dettaglio.getFasciaOraria()
                + " | Stato: " + dettaglio.getStato()
                + " | Importo: EUR " + String.format(Locale.ROOT, "%.2f", dettaglio.getImportoTotale()));
    }

    @Override
    public void mostraEsitoCancellazione(boolean esito, String messaggio) {
        io.println((esito ? "[OK] " : "[ERRORE] ") + messaggio);
    }

    private void caricaEMostraElenco(String sid) {
        try {
            List<DettaglioPrenotazioneBean> attive = gestisciController.recuperaPrenotazioniAttive(sid);
            List<DettaglioPrenotazioneBean> storico = gestisciController.recuperaStoricoPrenotazioni(sid);
            mostraElencoPrenotazioni(attive, storico);
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void caricaDettaglio(String sid) {
        String codice = io.readLine("Codice prenotazione: ");
        try {
            mostraDettaglioECodice(gestisciController.recuperaDettaglioPrenotazione(sid, codice));
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void eseguiCancellazione(String sid) {
        String codice = io.readLine("Codice prenotazione da cancellare: ");
        try {
            String msg = gestisciController.cancellaPrenotazione(sid, codice);
            mostraEsitoCancellazione(true, msg);
        } catch (StudyHubException e) {
            mostraEsitoCancellazione(false, e.getMessage());
        }
    }

    private void eseguiRecensione(String sid) {
        String codice = io.readLine("Codice prenotazione completata: ");
        int voto = io.readInt("Punteggio (1-5): ", 0);
        String commento = io.readLine("Commento: ");
        try {
            recensioneController.pubblicaRecensione(sid, new RecensioneBean(codice, voto, commento));
            io.println("[OK] Recensione pubblicata con successo!");
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void mostraRecensioniAula(String sid) {
        String codiceAula = io.readLine("Codice aula: ");
        try {
            List<RecensioneBean> lista = recensioneController.recuperaRecensioniAula(sid, codiceAula);
            if (lista.isEmpty()) {
                io.println("[INFO] Nessuna recensione trovata per " + codiceAula);
                return;
            }
            for (RecensioneBean r : lista) {
                io.println("[" + r.punteggio() + "/5] (" + r.codicePrenotazione() + ") " + r.commento());
            }
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    private void stampaLista(List<DettaglioPrenotazioneBean> lista) {
        if (lista.isEmpty()) {
            io.println("  (nessuna)");
            return;
        }
        for (DettaglioPrenotazioneBean d : lista) {
            io.println("  " + d.getCodiceUnivoco() + " | " + d.getNomeAula()
                    + " | Posto " + d.getCodicePostazione()
                    + " | " + d.getDataSessione() + " " + d.getFasciaOraria()
                    + " | " + d.getStato());
        }
    }
}
