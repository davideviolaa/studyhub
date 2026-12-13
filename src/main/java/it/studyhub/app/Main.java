package it.studyhub.app;

import it.studyhub.boundary.view.cli.CliIo;
import it.studyhub.boundary.view.factory.CliViewFactory;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.boundary.view.javafx.StudyHubFxApp;
import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.config.UiMode;
import javafx.application.Application;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Punto di ingresso principale dell'applicazione StudyHub.
 * Supporta la configurazione da {@code config.properties} e l'override tramite
 * argomenti da riga di comando ({@code --mode=DEMO|FILESYSTEM|JDBC}, {@code --ui=JAVAFX|CLI}).
 */
public final class Main {

    private static final String PREFIX_MODE = "--mode=";
    private static final String PREFIX_UI = "--ui=";

    private Main() {
        // Entry point statico
    }

    static void main(String[] args) {
        applyCommandLineOverrides(args);
        AppContext context = AppContext.getInstance();
        context.initializeFromConfig();
        context.seedFileSystemIfEmpty();

        UiMode uiMode = AppConfig.getInstance().getUiMode();
        if (uiMode == UiMode.CLI) {
            launchCli();
        } else {
            Application.launch(StudyHubFxApp.class, args);
        }
    }

    static void applyCommandLineOverrides(String[] args) {
        if (args == null) {
            return;
        }
        AppConfig config = AppConfig.getInstance();
        for (String arg : args) {
            if (arg == null) {
                continue;
            }
            String trimmed = arg.trim();
            if (trimmed.startsWith(PREFIX_MODE)) {
                String raw = trimmed.substring(PREFIX_MODE.length()).toUpperCase(Locale.ROOT);
                config.setPersistenceMode(PersistenceMode.valueOf(raw));
            } else if (trimmed.startsWith(PREFIX_UI)) {
                String raw = trimmed.substring(PREFIX_UI.length()).toUpperCase(Locale.ROOT);
                config.setUiMode(UiMode.valueOf(raw));
            }
        }
    }

    private static void launchCli() {
        try (InputStreamReader isr = new InputStreamReader(System.in, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(isr);
             FileOutputStream fos = new FileOutputStream(FileDescriptor.out);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             PrintWriter out = new PrintWriter(osw, true)) {
            CliViewFactory.setSharedIo(new CliIo(in, out));
            ViewFactory.init(UiMode.CLI);
            ViewFactory.getInstance().createLoginView().display();
        } catch (IOException e) {
            throw new IllegalStateException("Errore I/O durante l'esecuzione dell'interfaccia CLI", e);
        } finally {
            CliViewFactory.setSharedIo(null);
            AppContext.getInstance().shutdown();
        }
    }
}
