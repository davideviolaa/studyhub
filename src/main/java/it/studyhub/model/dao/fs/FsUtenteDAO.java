package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione FileSystem (CSV) di UtenteDAO.
 */
public class FsUtenteDAO implements UtenteDAO {

    private static final String FILE_NAME = "utenti.csv";
    private static final String HEADER = "ruolo;nome;cognome;email;password;attivo;codiceIdentificativo;dettaglio";

    private static final int COL_RUOLO = 0;
    private static final int COL_NOME = 1;
    private static final int COL_COGNOME = 2;
    private static final int COL_EMAIL = 3;
    private static final int COL_PASSWORD = 4;
    private static final int COL_ATTIVO = 5;
    private static final int COL_IDENTIFICATIVO = 6;
    private static final int COL_DETTAGLIO = 7;
    private static final int MIN_COLUMNS = 8;

    private final Path utentiFile;

    public FsUtenteDAO(Path dataDir) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.utentiFile = dataDir.resolve(FILE_NAME);
    }

    @Override
    public Utente findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String target = email.trim().toLowerCase(Locale.ROOT);
        for (String[] row : CsvUtils.readRows(utentiFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_EMAIL].trim().toLowerCase(Locale.ROOT).equals(target)) {
                return mapRowToUtente(row);
            }
        }
        return null;
    }

    @Override
    public boolean existsByMatricola(String matricola) {
        if (matricola == null || matricola.isBlank()) {
            return false;
        }
        String target = matricola.trim();
        for (String[] row : CsvUtils.readRows(utentiFile)) {
            if (row.length >= MIN_COLUMNS
                    && Studente.RUOLO.equalsIgnoreCase(row[COL_RUOLO])
                    && row[COL_IDENTIFICATIVO].trim().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Studente> findAllStudenti() {
        List<Studente> studenti = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(utentiFile)) {
            if (row.length >= MIN_COLUMNS && Studente.RUOLO.equalsIgnoreCase(row[COL_RUOLO])) {
                studenti.add((Studente) mapRowToUtente(row));
            }
        }
        return studenti;
    }

    @Override
    public void save(Utente utente) {
        Objects.requireNonNull(utente, "L'utente da salvare non puo' essere null");
        List<String[]> rows = CsvUtils.readRows(utentiFile);
        String[] nuovaRiga = mapUtenteToRow(utente);
        String emailTarget = utente.getEmail().toLowerCase(Locale.ROOT);

        boolean updated = false;
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row.length >= MIN_COLUMNS && row[COL_EMAIL].trim().toLowerCase(Locale.ROOT).equals(emailTarget)) {
                rows.set(i, nuovaRiga);
                updated = true;
                break;
            }
        }
        if (!updated) {
            rows.add(nuovaRiga);
        }
        CsvUtils.writeRows(utentiFile, HEADER, rows);
    }

    private static Utente mapRowToUtente(String[] row) {
        String ruolo = row[COL_RUOLO].trim().toUpperCase(Locale.ROOT);
        boolean attivo = Boolean.parseBoolean(row[COL_ATTIVO]);
        if (Studente.RUOLO.equals(ruolo)) {
            return new Studente(row[COL_NOME], row[COL_COGNOME], row[COL_EMAIL], row[COL_PASSWORD],
                    row[COL_IDENTIFICATIVO], row[COL_DETTAGLIO], attivo);
        }
        if (Gestore.RUOLO.equals(ruolo)) {
            return new Gestore(row[COL_NOME], row[COL_COGNOME], row[COL_EMAIL], row[COL_PASSWORD],
                    row[COL_IDENTIFICATIVO], row[COL_DETTAGLIO], attivo);
        }
        throw new DAOException("Ruolo utente non riconosciuto nel file CSV: " + ruolo);
    }

    private static String[] mapUtenteToRow(Utente utente) {
        if (utente instanceof Studente studente) {
            return new String[]{
                    Studente.RUOLO,
                    studente.getNome(),
                    studente.getCognome(),
                    studente.getEmail(),
                    studente.getPassword(),
                    Boolean.toString(studente.isAttivo()),
                    studente.getMatricola(),
                    studente.getUniversita()
            };
        }
        if (utente instanceof Gestore gestore) {
            return new String[]{
                    Gestore.RUOLO,
                    gestore.getNome(),
                    gestore.getCognome(),
                    gestore.getEmail(),
                    gestore.getPassword(),
                    Boolean.toString(gestore.isAttivo()),
                    gestore.getCodiceOperatore(),
                    gestore.getTelefonoServizio()
            };
        }
        throw new DAOException("Tipo di utente non supportato per la persistenza CSV: " + utente.getClass().getSimpleName());
    }
}
