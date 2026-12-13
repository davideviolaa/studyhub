package it.studyhub.boundary.view.factory;

import it.studyhub.boundary.view.GestioneAuleView;
import it.studyhub.boundary.view.GestionePrenotazioniView;
import it.studyhub.boundary.view.LoginView;
import it.studyhub.boundary.view.PrenotazioneView;
import it.studyhub.boundary.view.cli.CliGestioneAuleView;
import it.studyhub.boundary.view.cli.CliGestionePrenotazioniView;
import it.studyhub.boundary.view.cli.CliIo;
import it.studyhub.boundary.view.cli.CliLoginView;
import it.studyhub.boundary.view.cli.CliPrenotazioneView;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Concrete Factory della modalita' CLI (interfaccia testuale da terminale).
 */
public class CliViewFactory extends ViewFactory {

    private static final AtomicReference<CliIo> SHARED_IO = new AtomicReference<>();

    private final CliIo io;

    public CliViewFactory() {
        this(resolveIo());
    }

    public CliViewFactory(CliIo io) {
        this.io = Objects.requireNonNull(io, "CliIo non puo' essere null");
    }

    public static void setSharedIo(CliIo io) {
        SHARED_IO.set(io);
    }

    private static CliIo resolveIo() {
        CliIo configured = SHARED_IO.get();
        if (configured != null) {
            return configured;
        }
        return new CliIo(new BufferedReader(new StringReader("")), new PrintWriter(new StringWriter(), true));
    }

    @Override
    public LoginView createLoginView() {
        return new CliLoginView(io);
    }

    @Override
    public PrenotazioneView createPrenotazioneView() {
        return new CliPrenotazioneView(io);
    }

    @Override
    public GestionePrenotazioniView createGestionePrenotazioniView() {
        return new CliGestionePrenotazioniView(io);
    }

    @Override
    public GestioneAuleView createGestioneAuleView() {
        return new CliGestioneAuleView(io);
    }
}
