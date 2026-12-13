package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.boundary.view.factory.JavaFXViewFactory;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.config.UiMode;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe di avvio del toolkit JavaFX. Imposta lo Stage primario sulla
 * {@link JavaFXViewFactory} e apre la vista iniziale tramite {@link ViewFactory}.
 */
public class StudyHubFxApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        JavaFXViewFactory.setPrimaryStage(primaryStage);
        if (!(ViewFactory.getInstance() instanceof JavaFXViewFactory)) {
            ViewFactory.init(UiMode.JAVAFX);
        }
        ViewFactory.getInstance().createLoginView().display();
    }

    @Override
    public void stop() {
        AppContext.getInstance().shutdown();
    }
}
