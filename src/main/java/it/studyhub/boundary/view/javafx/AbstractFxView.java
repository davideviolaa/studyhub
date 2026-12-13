package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.StudyHubView;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.controller.LoginController;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

/**
 * Superclasse astratta comune alle viste JavaFX: centralizza la gestione dello Stage,
 * della sessione attiva, del logout e degli helper per aggiornare i controlli UI.
 */
public abstract class AbstractFxView implements StudyHubView {

    protected static final String STYLE_OK = "status-ok";
    protected static final String STYLE_ERROR = "status-error";
    protected static final String STYLE_WARN = "status-warn";

    private final Stage stage;
    private final LoginController loginController;
    private String ultimoMessaggio;

    protected AbstractFxView(Stage stage) {
        this.stage = stage;
        this.loginController = new LoginController();
    }

    @Override
    public void close() {
        if (stage != null) {
            stage.close();
        }
    }

    public String getUltimoMessaggio() {
        return ultimoMessaggio;
    }

    protected Stage getStage() {
        return stage;
    }

    protected LoginController getLoginController() {
        return loginController;
    }

    protected void registraMessaggio(String messaggio, Label target, String styleClass) {
        this.ultimoMessaggio = messaggio;
        if (target != null) {
            target.setText(messaggio);
            target.getStyleClass().setAll(styleClass);
        }
    }

    protected String requireSessionId() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione == null) {
            showError("Sessione non attiva.");
            return null;
        }
        return sessione.sessionId();
    }

    protected void eseguiLogout() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione != null) {
            loginController.logout(sessione.sessionId());
            AppContext.getInstance().pulisciSessioneCorrente();
        }
        if (stage != null) {
            ViewFactory.getInstance().createLoginView().display();
        }
    }

    protected static void popolaListView(ListView<String> view, List<String> items) {
        if (view != null) {
            view.getItems().setAll(items);
        }
    }

    protected static void popolaComboBox(ComboBox<String> combo, List<String> items) {
        if (combo != null) {
            combo.getItems().setAll(items);
            if (!items.isEmpty()) {
                combo.getSelectionModel().selectFirst();
            }
        }
    }

    protected static int parseIntSafe(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException _) {
            return fallback;
        }
    }

    protected static double parseDoubleSafe(String raw, double fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException _) {
            return fallback;
        }
    }
}
