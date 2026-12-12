package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.enumerations.StatoPostazione;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;

import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Implementazione FileSystem (CSV) di AulaStudioDAO e dei relativi aggregati.
 */
public class FsAulaStudioDAO implements AulaStudioDAO {

    private static final String HEADER_AULE =
            "codiceAula;nome;indirizzo;capienzaMassima;tariffaOraria;serviziInclusi;attiva";
    private static final String HEADER_POSTAZIONI =
            "codiceAula;codicePostazione;zona;dotazioneBase;stato";
    private static final String HEADER_FASCE =
            "codiceAula;oraInizio;oraFine;coefficienteTariffa";
    private static final String HEADER_SERVIZI =
            "codiceAula;codiceServizio;nome;descrizione;costoUnitario;tipoTariffa;disponibile";
    private static final String HEADER_GESTORE_AULE = "codiceOperatore;codiceAula";

    private static final int AULA_COLS = 7;
    private static final int POSTAZIONE_COLS = 5;
    private static final int FASCIA_COLS = 4;
    private static final int SERVIZIO_COLS = 7;
    private static final int GESTORE_AULA_COLS = 2;

    private final Path auleFile;
    private final Path postazioniFile;
    private final Path fasceFile;
    private final Path serviziFile;
    private final Path gestoreAuleFile;

    public FsAulaStudioDAO(Path dataDir) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.auleFile = dataDir.resolve("aule_studio.csv");
        this.postazioniFile = dataDir.resolve("postazioni.csv");
        this.fasceFile = dataDir.resolve("fasce_orarie.csv");
        this.serviziFile = dataDir.resolve("servizi_extra.csv");
        this.gestoreAuleFile = dataDir.resolve("gestore_aule.csv");
    }

    @Override
    public List<AulaStudio> findAllAttive() {
        List<AulaStudio> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(auleFile)) {
            if (row.length >= AULA_COLS && Boolean.parseBoolean(row[6])) {
                result.add(hydrateAula(row));
            }
        }
        return result;
    }

    @Override
    public AulaStudio findByCodice(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return null;
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        for (String[] row : CsvUtils.readRows(auleFile)) {
            if (row.length >= AULA_COLS && row[0].trim().equalsIgnoreCase(target)) {
                return hydrateAula(row);
            }
        }
        return null;
    }

    @Override
    public List<AulaStudio> findByGestore(String codiceOperatore) {
        if (codiceOperatore == null || codiceOperatore.isBlank()) {
            return List.of();
        }
        String target = codiceOperatore.trim().toUpperCase(Locale.ROOT);
        Set<String> codiciAula = new HashSet<>();
        for (String[] row : CsvUtils.readRows(gestoreAuleFile)) {
            if (row.length >= GESTORE_AULA_COLS && row[0].trim().equalsIgnoreCase(target)) {
                codiciAula.add(row[1].trim().toUpperCase(Locale.ROOT));
            }
        }
        List<AulaStudio> result = new ArrayList<>();
        for (String codice : codiciAula) {
            AulaStudio aula = findByCodice(codice);
            if (aula != null) {
                result.add(aula);
            }
        }
        return result;
    }

    @Override
    public void saveOrUpdate(AulaStudio aula) {
        Objects.requireNonNull(aula, "L'aula studio da salvare non puo' essere null");
        String codice = aula.getCodiceAula().toUpperCase(Locale.ROOT);
        saveAulaRow(aula, codice);
        replacePostazioni(aula, codice);
        replaceFasceOrarie(aula, codice);
        replaceServiziExtra(aula, codice);
    }

    @Override
    public void associaGestore(String codiceOperatore, String codiceAula) {
        Objects.requireNonNull(codiceOperatore, "Il codice operatore non puo' essere null");
        Objects.requireNonNull(codiceAula, "Il codice aula non puo' essere null");
        String op = codiceOperatore.trim().toUpperCase(Locale.ROOT);
        String aula = codiceAula.trim().toUpperCase(Locale.ROOT);

        List<String[]> rows = CsvUtils.readRows(gestoreAuleFile);
        for (String[] row : rows) {
            if (row.length >= GESTORE_AULA_COLS
                    && row[0].trim().equalsIgnoreCase(op)
                    && row[1].trim().equalsIgnoreCase(aula)) {
                return;
            }
        }
        rows.add(new String[]{op, aula});
        CsvUtils.writeRows(gestoreAuleFile, HEADER_GESTORE_AULE, rows);
    }

    private void saveAulaRow(AulaStudio aula, String codice) {
        List<String[]> rows = CsvUtils.readRows(auleFile);
        String[] nuovaRiga = {
                codice,
                aula.getNome(),
                aula.getIndirizzo(),
                Integer.toString(aula.getCapienzaMassima()),
                Double.toString(aula.getTariffaOraria()),
                CsvUtils.joinList(aula.getServiziInclusi()),
                Boolean.toString(aula.isAttiva())
        };
        boolean updated = false;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).length >= AULA_COLS && rows.get(i)[0].trim().equalsIgnoreCase(codice)) {
                rows.set(i, nuovaRiga);
                updated = true;
                break;
            }
        }
        if (!updated) {
            rows.add(nuovaRiga);
        }
        CsvUtils.writeRows(auleFile, HEADER_AULE, rows);
    }

    private void replacePostazioni(AulaStudio aula, String codice) {
        List<String[]> rows = filterExcludingAula(CsvUtils.readRows(postazioniFile), codice);
        for (Postazione p : aula.getPostazioni()) {
            rows.add(new String[]{
                    codice,
                    p.getCodicePostazione(),
                    p.getZona(),
                    p.getDotazioneBase(),
                    p.getStato().name()
            });
        }
        CsvUtils.writeRows(postazioniFile, HEADER_POSTAZIONI, rows);
    }

    private void replaceFasceOrarie(AulaStudio aula, String codice) {
        List<String[]> rows = filterExcludingAula(CsvUtils.readRows(fasceFile), codice);
        for (FasciaOraria f : aula.getFasceOrarie()) {
            rows.add(new String[]{
                    codice,
                    f.getOraInizio().toString(),
                    f.getOraFine().toString(),
                    Double.toString(f.getCoefficienteTariffa())
            });
        }
        CsvUtils.writeRows(fasceFile, HEADER_FASCE, rows);
    }

    private void replaceServiziExtra(AulaStudio aula, String codice) {
        List<String[]> rows = filterExcludingAula(CsvUtils.readRows(serviziFile), codice);
        for (ServizioExtra s : aula.getServiziExtra()) {
            rows.add(new String[]{
                    codice,
                    s.getCodiceServizio(),
                    s.getNome(),
                    s.getDescrizione(),
                    Double.toString(s.getCostoUnitario()),
                    s.getTipoTariffa().name(),
                    Boolean.toString(s.isDisponibile())
            });
        }
        CsvUtils.writeRows(serviziFile, HEADER_SERVIZI, rows);
    }

    private static List<String[]> filterExcludingAula(List<String[]> rows, String codiceAula) {
        List<String[]> filtered = new ArrayList<>();
        for (String[] row : rows) {
            if (row.length > 0 && !row[0].trim().equalsIgnoreCase(codiceAula)) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    private AulaStudio hydrateAula(String[] row) {
        try {
            AulaStudio aula = new AulaStudio(
                    row[0],
                    row[1],
                    row[2],
                    Integer.parseInt(row[3].trim()),
                    Double.parseDouble(row[4].trim()),
                    CsvUtils.splitList(row[5]),
                    Boolean.parseBoolean(row[6].trim())
            );
            String codice = aula.getCodiceAula();
            loadPostazioni(aula, codice);
            loadFasceOrarie(aula, codice);
            loadServiziExtra(aula, codice);
            return aula;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Errore di parsing durante il caricamento dell'aula studio CSV", e);
        }
    }

    private void loadPostazioni(AulaStudio aula, String codiceAula) {
        for (String[] row : CsvUtils.readRows(postazioniFile)) {
            if (row.length >= POSTAZIONE_COLS && row[0].trim().equalsIgnoreCase(codiceAula)) {
                aula.aggiungiOAggiornaPostazione(new Postazione(
                        row[1],
                        row[2],
                        row[3],
                        StatoPostazione.valueOf(row[4].trim().toUpperCase(Locale.ROOT))
                ));
            }
        }
    }

    private void loadFasceOrarie(AulaStudio aula, String codiceAula) {
        for (String[] row : CsvUtils.readRows(fasceFile)) {
            if (row.length >= FASCIA_COLS && row[0].trim().equalsIgnoreCase(codiceAula)) {
                aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(
                        LocalTime.parse(row[1].trim()),
                        LocalTime.parse(row[2].trim()),
                        Double.parseDouble(row[3].trim())
                ));
            }
        }
    }

    private void loadServiziExtra(AulaStudio aula, String codiceAula) {
        for (String[] row : CsvUtils.readRows(serviziFile)) {
            if (row.length >= SERVIZIO_COLS && row[0].trim().equalsIgnoreCase(codiceAula)) {
                aula.aggiungiOAggiornaServizioExtra(new ServizioExtra(
                        row[1],
                        row[2],
                        row[3],
                        Double.parseDouble(row[4].trim()),
                        TipoTariffaServizio.valueOf(row[5].trim().toUpperCase(Locale.ROOT)),
                        Boolean.parseBoolean(row[6].trim())
                ));
            }
        }
    }
}
