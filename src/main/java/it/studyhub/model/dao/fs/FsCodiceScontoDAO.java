package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.enumerations.TipoSconto;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione FileSystem (CSV) di CodiceScontoDAO.
 */
public class FsCodiceScontoDAO implements CodiceScontoDAO {

    private static final String FILE_NAME = "codici_sconto.csv";
    private static final String HEADER =
            "codice;tipologia;tipoSconto;valoreSconto;universitaConvenzionata;dataScadenza;utilizzabile";

    private static final int COL_CODICE = 0;
    private static final int COL_TIPOLOGIA = 1;
    private static final int COL_TIPO_SCONTO = 2;
    private static final int COL_VALORE = 3;
    private static final int COL_UNIVERSITA = 4;
    private static final int COL_SCADENZA = 5;
    private static final int COL_UTILIZZABILE = 6;
    private static final int MIN_COLUMNS = 7;

    private final Path codiciFile;

    public FsCodiceScontoDAO(Path dataDir) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.codiciFile = dataDir.resolve(FILE_NAME);
    }

    @Override
    public CodiceSconto findByCodice(String codice) {
        if (codice == null || codice.isBlank()) {
            return null;
        }
        String target = codice.trim().toUpperCase(Locale.ROOT);
        for (String[] row : CsvUtils.readRows(codiciFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_CODICE].trim().equalsIgnoreCase(target)) {
                return mapRow(row);
            }
        }
        return null;
    }

    @Override
    public void save(CodiceSconto codiceSconto) {
        Objects.requireNonNull(codiceSconto, "Il codice sconto da salvare non puo' essere null");
        List<String[]> rows = CsvUtils.readRows(codiciFile);
        String[] nuovaRiga = toRow(codiceSconto);
        String target = codiceSconto.getCodice().toUpperCase(Locale.ROOT);

        boolean updated = false;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).length >= MIN_COLUMNS && rows.get(i)[COL_CODICE].trim().equalsIgnoreCase(target)) {
                rows.set(i, nuovaRiga);
                updated = true;
                break;
            }
        }
        if (!updated) {
            rows.add(nuovaRiga);
        }
        CsvUtils.writeRows(codiciFile, HEADER, rows);
    }

    @Override
    public void markAsUsed(String codice) {
        if (codice == null || codice.isBlank()) {
            return;
        }
        String target = codice.trim().toUpperCase(Locale.ROOT);
        List<String[]> rows = CsvUtils.readRows(codiciFile);
        boolean modified = false;
        for (String[] row : rows) {
            if (row.length >= MIN_COLUMNS && row[COL_CODICE].trim().equalsIgnoreCase(target)) {
                row[COL_UTILIZZABILE] = Boolean.FALSE.toString();
                modified = true;
                break;
            }
        }
        if (modified) {
            CsvUtils.writeRows(codiciFile, HEADER, rows);
        }
    }

    private static CodiceSconto mapRow(String[] row) {
        try {
            String universita = row[COL_UNIVERSITA].isBlank() ? null : row[COL_UNIVERSITA].trim();
            return new CodiceSconto(
                    row[COL_CODICE],
                    row[COL_TIPOLOGIA],
                    TipoSconto.valueOf(row[COL_TIPO_SCONTO].trim().toUpperCase(Locale.ROOT)),
                    Double.parseDouble(row[COL_VALORE].trim()),
                    universita,
                    LocalDate.parse(row[COL_SCADENZA].trim()),
                    Boolean.parseBoolean(row[COL_UTILIZZABILE].trim())
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Errore di parsing del codice sconto CSV", e);
        }
    }

    private static String[] toRow(CodiceSconto codiceSconto) {
        return new String[]{
                codiceSconto.getCodice(),
                codiceSconto.getTipologia(),
                codiceSconto.getTipoSconto().name(),
                Double.toString(codiceSconto.getValoreSconto()),
                codiceSconto.getUniversitaConvenzionata() != null ? codiceSconto.getUniversitaConvenzionata() : "",
                codiceSconto.getDataScadenza().toString(),
                Boolean.toString(codiceSconto.isUtilizzabile())
        };
    }
}
