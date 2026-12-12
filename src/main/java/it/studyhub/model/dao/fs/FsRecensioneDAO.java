package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Recensione;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione FileSystem (CSV) di RecensioneDAO.
 */
public class FsRecensioneDAO implements RecensioneDAO {

    private static final String FILE_NAME = "recensioni.csv";
    private static final String HEADER = "codicePrenotazione;codiceAula;punteggio;commento;dataPubblicazione";

    private static final int COL_PRENOTAZIONE = 0;
    private static final int COL_AULA = 1;
    private static final int COL_PUNTEGGIO = 2;
    private static final int COL_COMMENTO = 3;
    private static final int COL_DATA = 4;
    private static final int MIN_COLUMNS = 5;

    private final Path recensioniFile;
    private final PrenotazioneDAO prenotazioneDAO;

    public FsRecensioneDAO(Path dataDir, PrenotazioneDAO prenotazioneDAO) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.recensioniFile = dataDir.resolve(FILE_NAME);
        this.prenotazioneDAO = Objects.requireNonNull(prenotazioneDAO, "PrenotazioneDAO non puo' essere null");
    }

    @Override
    public void save(Recensione recensione) {
        Objects.requireNonNull(recensione, "La recensione da salvare non puo' essere null");
        String codicePren = recensione.getPrenotazione().getCodiceUnivoco();
        if (codicePren == null || codicePren.isBlank()) {
            throw new DAOException("Impossibile salvare una recensione senza codice prenotazione univoco");
        }
        List<String[]> rows = CsvUtils.readRows(recensioniFile);
        String[] nuovaRiga = {
                codicePren,
                recensione.getAulaStudio().getCodiceAula(),
                Integer.toString(recensione.getPunteggio()),
                recensione.getCommento(),
                recensione.getDataPubblicazione().toString()
        };
        rows.add(nuovaRiga);
        CsvUtils.writeRows(recensioniFile, HEADER, rows);
    }

    @Override
    public List<Recensione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        List<Recensione> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(recensioniFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_AULA].trim().equalsIgnoreCase(target)) {
                result.add(hydrateRecensione(row));
            }
        }
        return result;
    }

    @Override
    public boolean existsByPrenotazione(String codicePrenotazione) {
        if (codicePrenotazione == null || codicePrenotazione.isBlank()) {
            return false;
        }
        String target = codicePrenotazione.trim().toUpperCase(Locale.ROOT);
        for (String[] row : CsvUtils.readRows(recensioniFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_PRENOTAZIONE].trim().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    private Recensione hydrateRecensione(String[] row) {
        try {
            Prenotazione prenotazione = prenotazioneDAO.findByCodice(row[COL_PRENOTAZIONE]);
            if (prenotazione == null) {
                throw new DAOException("Prenotazione non trovata per la recensione CSV: " + row[COL_PRENOTAZIONE]);
            }
            return new Recensione(
                    Integer.parseInt(row[COL_PUNTEGGIO].trim()),
                    row[COL_COMMENTO],
                    LocalDate.parse(row[COL_DATA].trim()),
                    prenotazione.getStudente(),
                    prenotazione.getAulaStudio(),
                    prenotazione
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Errore di parsing della recensione CSV", e);
        }
    }
}
