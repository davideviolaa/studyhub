package it.studyhub.boundary.view.javafx;

import it.studyhub.exception.ViewException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Utility centralizzata per il caricamento delle schermate FXML JavaFX
 * con applicazione del foglio di stile condiviso {@code studyhub.css}.
 */
public final class FxSceneManager {

    private static final String CSS_PATH = "/css/studyhub.css";

    private FxSceneManager() {
        // Classe utility
    }

    public static void loadScene(Stage stage, String fxmlPath, Object controller, String title) {
        if (stage == null) {
            return;
        }
        Objects.requireNonNull(fxmlPath, "Il percorso FXML non puo' essere null");
        URL fxmlUrl = FxSceneManager.class.getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new ViewException("Risorsa FXML non trovata: " + fxmlPath);
        }
        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            loader.setControllerFactory(_ -> controller);
            Parent root = loader.load();
            Scene scene = new Scene(root);
            URL cssUrl = FxSceneManager.class.getResource(CSS_PATH);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new ViewException("Errore durante il caricamento della schermata: " + fxmlPath, e);
        }
    }
}
