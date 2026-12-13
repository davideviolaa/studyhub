package it.studyhub.boundary.view.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Adapter di I/O testuale per tutte le viste CLI.
 * Consente l'esecuzione da terminale senza dipendere direttamente da System.out
 * e rende i flussi interattivi completamente testabili in JUnit 5.
 */
public final class CliIo {

    private final BufferedReader reader;
    private final PrintWriter writer;
    private final AtomicBoolean eofReached = new AtomicBoolean(false);

    public CliIo(BufferedReader reader, PrintWriter writer) {
        this.reader = Objects.requireNonNull(reader, "BufferedReader non puo' essere null");
        this.writer = Objects.requireNonNull(writer, "PrintWriter non puo' essere null");
    }

    public void println(String line) {
        writer.println(line);
        writer.flush();
    }

    public void println() {
        writer.println();
        writer.flush();
    }

    public String readLine(String prompt) {
        writer.print(prompt);
        writer.flush();
        try {
            String line = reader.readLine();
            if (line == null) {
                eofReached.set(true);
                return "";
            }
            return line.trim();
        } catch (IOException _) {
            eofReached.set(true);
            return "";
        }
    }

    public int readInt(String prompt, int defaultValue) {
        String raw = readLine(prompt);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException _) {
            return defaultValue;
        }
    }

    public double readDouble(String prompt, double defaultValue) {
        String raw = readLine(prompt).replace(',', '.');
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException _) {
            return defaultValue;
        }
    }

    public boolean isEof() {
        return eofReached.get();
    }
}
