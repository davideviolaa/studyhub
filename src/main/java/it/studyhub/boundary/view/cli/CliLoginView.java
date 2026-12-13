package it.studyhub.boundary.view.cli;

import it.studyhub.app.AppContext;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.RegistrazioneBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.LoginView;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.controller.InviaComunicazioniController;
import it.studyhub.controller.LoginController;
import it.studyhub.controller.RegistrazioneController;
import it.studyhub.exception.StudyHubException;

import java.util.List;
import java.util.Objects;

/**
 * Implementazione CLI di {@link LoginView} che gestisce accesso, registrazione
 * e navigazione verso l'area Studente o Gestore (VOPC 01 e VOPC 02).
 */
public class CliLoginView implements LoginView {

    private static final String RUOLO_GESTORE = "GESTORE";
    private static final String SEPARATORE = "========================================";
    private static final String PROMPT_SCELTA = "Scelta > ";

    private final CliIo io;
    private final LoginController loginController;
    private final RegistrazioneController registrazioneController;
    private final InviaComunicazioniController comunicazioniController;
    private boolean attiva;

    public CliLoginView(CliIo io) {
        this.io = Objects.requireNonNull(io, "CliIo non puo' essere null");
        this.loginController = new LoginController();
        this.registrazioneController = new RegistrazioneController();
        this.comunicazioniController = new InviaComunicazioniController(
                AppContext.getInstance().getEmailBoundary());
    }

    @Override
    public void display() {
        this.attiva = true;
        while (attiva && !io.isEof()) {
            io.println();
            io.println(SEPARATORE);
            io.println("  STUDYHUB - Prenotazione Aule Studio");
            io.println(SEPARATORE);
            io.println("1. Accedi (Studente / Gestore)");
            io.println("2. Registrati come Studente");
            io.println("0. Esci");
            String scelta = io.readLine(PROMPT_SCELTA);
            gestisciSceltaIniziale(scelta);
        }
    }

    @Override
    public void close() {
        this.attiva = false;
    }

    @Override
    public void showError(String message) {
        io.println("[ERRORE] " + message);
    }

    @Override
    public void confermaAutenticazione(SessioneBean sessione) {
        AppContext.getInstance().setSessioneCorrente(sessione);
        io.println("[OK] Accesso effettuato come " + sessione.email()
                + " (" + sessione.ruoloAutenticato() + ")");
        if (RUOLO_GESTORE.equalsIgnoreCase(sessione.ruoloAutenticato())) {
            ViewFactory.getInstance().createGestioneAuleView().display();
        } else {
            eseguiMenuStudente(sessione);
        }
        loginController.logout(sessione.sessionId());
        AppContext.getInstance().pulisciSessioneCorrente();
        io.println("[INFO] Logout completato.");
    }

    @Override
    public void comunicaErroreAutenticazione(String motivo) {
        showError("Autenticazione fallita: " + motivo);
    }

    private void gestisciSceltaIniziale(String scelta) {
        switch (scelta) {
            case "1" -> eseguiLogin();
            case "2" -> eseguiRegistrazione();
            case "0", "" -> close();
            default -> showError("Opzione non valida.");
        }
    }

    private void eseguiLogin() {
        String email = io.readLine("Email: ");
        String password = io.readLine("Password: ");
        try {
            SessioneBean sessione = loginController.autenticaUtente(new CredenzialiBean(email, password));
            confermaAutenticazione(sessione);
        } catch (StudyHubException e) {
            comunicaErroreAutenticazione(e.getMessage());
        }
    }

    private void eseguiRegistrazione() {
        String nome = io.readLine("Nome: ");
        String cognome = io.readLine("Cognome: ");
        String email = io.readLine("Email istituzionale: ");
        String password = io.readLine("Password (min 6 caratteri): ");
        String matricola = io.readLine("Matricola: ");
        String universita = io.readLine("Universita': ");
        RegistrazioneBean bean = new RegistrazioneBean(nome, cognome, email, password, matricola, universita);
        try {
            registrazioneController.registraNuovoStudente(bean);
            io.println("[OK] Registrazione completata! Ora puoi effettuare l'accesso.");
        } catch (StudyHubException e) {
            showError("Registrazione fallita: " + e.getMessage());
        }
    }

    private void eseguiMenuStudente(SessioneBean sessione) {
        boolean inSessione = true;
        while (inSessione && !io.isEof()) {
            io.println();
            io.println("--- AREA STUDENTE (" + sessione.email() + ") ---");
            io.println("1. Prenota una Postazione");
            io.println("2. Le mie Prenotazioni e Recensioni");
            io.println("3. Comunicazioni e Avvisi");
            io.println("0. Logout");
            String scelta = io.readLine(PROMPT_SCELTA);
            switch (scelta) {
                case "1" -> ViewFactory.getInstance().createPrenotazioneView().display();
                case "2" -> ViewFactory.getInstance().createGestionePrenotazioniView().display();
                case "3" -> mostraComunicazioni(sessione.sessionId());
                case "0", "" -> inSessione = false;
                default -> showError("Opzione non valida.");
            }
        }
    }

    private void mostraComunicazioni(String sessionId) {
        try {
            List<ComunicazioneBean> lista = comunicazioniController.recuperaComunicazioni(sessionId);
            if (lista.isEmpty()) {
                io.println("[INFO] Nessuna comunicazione presente.");
                return;
            }
            io.println("--- COMUNICAZIONI ---");
            for (ComunicazioneBean c : lista) {
                String sede = c.codiceAula() != null ? c.codiceAula() : "TUTTE LE SEDI";
                io.println("[" + c.tipologiaAvviso() + " | " + sede + "] " + c.oggetto() + ": " + c.testoMessaggio());
            }
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }
}
