package it.studyhub.boundary.view.factory;

import it.studyhub.boundary.view.GestioneAuleView;
import it.studyhub.boundary.view.GestionePrenotazioniView;
import it.studyhub.boundary.view.LoginView;
import it.studyhub.boundary.view.PrenotazioneView;
import it.studyhub.config.AppConfig;
import it.studyhub.config.UiMode;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Abstract Factory + Singleton per la doppia interfaccia utente (DP2):
 * disaccoppia il resto dell'applicazione dalla tecnologia di presentazione (JavaFX o CLI).
 */
public abstract class ViewFactory {

    private static final AtomicReference<ViewFactory> INSTANCE = new AtomicReference<>();

    protected ViewFactory() {
        // Sottoclassi concrete della famiglia Abstract Factory View
    }

    public static void init(UiMode mode) {
        Objects.requireNonNull(mode, "UiMode non puo' essere null");
        INSTANCE.set(createFactoryForMode(mode));
    }

    public static ViewFactory getInstance() {
        ViewFactory current = INSTANCE.get();
        if (current != null) {
            return current;
        }
        return INSTANCE.updateAndGet(existing -> existing != null
                ? existing
                : createFactoryForMode(AppConfig.getInstance().getUiMode()));
    }

    public static void reset() {
        INSTANCE.set(null);
    }

    private static ViewFactory createFactoryForMode(UiMode mode) {
        return switch (mode) {
            case JAVAFX -> new JavaFXViewFactory();
            case CLI -> new CliViewFactory();
        };
    }

    public abstract LoginView createLoginView();

    public abstract PrenotazioneView createPrenotazioneView();

    public abstract GestionePrenotazioniView createGestionePrenotazioniView();

    public abstract GestioneAuleView createGestioneAuleView();
}
