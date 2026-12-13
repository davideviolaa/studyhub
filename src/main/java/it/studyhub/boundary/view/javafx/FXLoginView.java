package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.CredenzialiBean;
import it.studyhub.bean.RegistrazioneBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.LoginView;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.controller.RegistrazioneController;
import it.studyhub.exception.StudyHubException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Implementazione JavaFX (FXML) di {@link LoginView} per i casi d'uso
 * Login e Registrati (VOPC 01 e VOPC 02).
 */
public class FXLoginView extends AbstractFxView implements LoginView {

    private static final String FXML_PATH = "/fxml/login.fxml";
    private static final String RUOLO_GESTORE = "GESTORE";

    private final RegistrazioneController registrazioneController;

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label feedbackLabel;
    @FXML
    private TextField regNomeField;
    @FXML
    private TextField regCognomeField;
    @FXML
    private TextField regEmailField;
    @FXML
    private PasswordField regPasswordField;
    @FXML
    private TextField regMatricolaField;
    @FXML
    private TextField regUniversitaField;
    @FXML
    private Label regFeedbackLabel;

    public FXLoginView(Stage stage) {
        super(stage);
        this.registrazioneController = new RegistrazioneController();
    }

    @Override
    public void display() {
        FxSceneManager.loadScene(getStage(), FXML_PATH, this, "StudyHub - Accesso");
    }

    @Override
    public void showError(String message) {
        registraMessaggio(message, feedbackLabel, STYLE_ERROR);
    }

    @Override
    public void confermaAutenticazione(SessioneBean sessione) {
        AppContext.getInstance().setSessioneCorrente(sessione);
        registraMessaggio("Accesso riuscito: " + sessione.email(), feedbackLabel, STYLE_OK);
        if (getStage() != null) {
            if (RUOLO_GESTORE.equalsIgnoreCase(sessione.ruoloAutenticato())) {
                ViewFactory.getInstance().createGestioneAuleView().display();
            } else {
                ViewFactory.getInstance().createPrenotazioneView().display();
            }
        }
    }

    @Override
    public void comunicaErroreAutenticazione(String motivo) {
        showError(motivo);
    }

    public SessioneBean eseguiLogin(String email, String password) {
        try {
            SessioneBean sessione = getLoginController().autenticaUtente(new CredenzialiBean(email, password));
            confermaAutenticazione(sessione);
            return sessione;
        } catch (StudyHubException e) {
            comunicaErroreAutenticazione(e.getMessage());
            return null;
        }
    }

    public boolean eseguiRegistrazione(RegistrazioneBean bean) {
        try {
            registrazioneController.registraNuovoStudente(bean);
            registraMessaggio("Registrazione completata! Ora puoi accedere.", regFeedbackLabel, STYLE_OK);
            return true;
        } catch (StudyHubException e) {
            registraMessaggio(e.getMessage(), regFeedbackLabel, STYLE_ERROR);
            return false;
        }
    }

    @FXML
    private void onAccediClick() {
        eseguiLogin(emailField.getText(), passwordField.getText());
    }

    @FXML
    private void onRegistratiClick() {
        eseguiRegistrazione(new RegistrazioneBean(
                regNomeField.getText(),
                regCognomeField.getText(),
                regEmailField.getText(),
                regPasswordField.getText(),
                regMatricolaField.getText(),
                regUniversitaField.getText()));
    }
}
