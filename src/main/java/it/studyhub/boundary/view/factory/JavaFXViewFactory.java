package it.studyhub.boundary.view.factory;

import it.studyhub.boundary.view.GestioneAuleView;
import it.studyhub.boundary.view.GestionePrenotazioniView;
import it.studyhub.boundary.view.LoginView;
import it.studyhub.boundary.view.PrenotazioneView;
import it.studyhub.boundary.view.javafx.FXGestioneAuleView;
import it.studyhub.boundary.view.javafx.FXGestionePrenotazioniView;
import it.studyhub.boundary.view.javafx.FXLoginView;
import it.studyhub.boundary.view.javafx.FXPrenotazioneView;
import javafx.stage.Stage;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Concrete Factory della modalita' JAVAFX (schermate grafiche FXML).
 */
public class JavaFXViewFactory extends ViewFactory {

    private static final AtomicReference<Stage> PRIMARY_STAGE = new AtomicReference<>();

    public static void setPrimaryStage(Stage stage) {
        PRIMARY_STAGE.set(stage);
    }

    @Override
    public LoginView createLoginView() {
        return new FXLoginView(PRIMARY_STAGE.get());
    }

    @Override
    public PrenotazioneView createPrenotazioneView() {
        return new FXPrenotazioneView(PRIMARY_STAGE.get());
    }

    @Override
    public GestionePrenotazioniView createGestionePrenotazioniView() {
        return new FXGestionePrenotazioniView(PRIMARY_STAGE.get());
    }

    @Override
    public GestioneAuleView createGestioneAuleView() {
        return new FXGestioneAuleView(PRIMARY_STAGE.get());
    }
}
