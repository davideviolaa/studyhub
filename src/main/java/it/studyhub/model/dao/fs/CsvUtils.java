package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility per la lettura e scrittura sicura di file CSV UTF-8 con separatore punto e virgola.
 */
public final class CsvUtils {

    private static final char DELIMITER = ';';
    private static final char ESCAPE = '\\';
    private static final String LIST_SEPARATOR = "|";

    private CsvUtils() {
        // Classe utility
    }

    public static List<String[]> readRows(Path file) {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<String[]> rows = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.isBlank()) {
                    rows.add(parseLine(line));
                }
            }
            return rows;
        } catch (IOException e) {
            throw new DAOException("Errore durante la lettura del file CSV: " + file, e);
        }
    }

    public static void writeRows(Path file, String header, List<String[]> rows) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = new ArrayList<>(rows.size() + 1);
            lines.add(header);
            for (String[] row : rows) {
                lines.add(formatLine(row));
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DAOException("Errore durante la scrittura del file CSV: " + file, e);
        }
    }

    public static String formatLine(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(DELIMITER);
            }
            sb.append(escapeField(fields[i]));
        }
        return sb.toString();
    }

    public static String[] parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                current.append(c);
                escaping = false;
            } else if (c == ESCAPE) {
                escaping = true;
            } else if (c == DELIMITER) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(String[]::new);
    }

    public static String joinList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return String.join(LIST_SEPARATOR, values);
    }

    public static List<String> splitList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String[] parts = raw.split("\\|");
        List<String> result = new ArrayList<>(parts.length);
        for (String part : parts) {
            if (!part.isBlank()) {
                result.add(part.trim());
            }
        }
        return result;
    }

    private static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace("\r", "")
                .replace("\n", " ");
    }
}
