package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.Utente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione FileSystem (CSV) di PrenotazioneDAO con ricostruzione completa
 * dei riferimenti ad Entity di dominio (Studente, AulaStudio, Postazione, Servizi, Sconto).
 */
public class FsPrenotazioneDAO implements PrenotazioneDAO {

    private static final String FILE_NAME = "prenotazioni.csv";
    private static final String HEADER = "idBozza;codiceUnivoco;emailStudente;codiceAula;codicePostazione;"
            + "dataSessione;oraInizio;oraFine;codiciServiziExtra;codiceSconto;importoTotale;stato;timestampCreazione";

    private static final int COL_ID_BOZZA = 0;
    private static final int COL_CODICE_UNIVOCO = 1;
    private static final int COL_EMAIL_STUDENTE = 2;
    private static final int COL_CODICE_AULA = 3;
    private static final int COL_CODICE_POSTAZIONE = 4;
    private static final int COL_DATA_SESSIONE = 5;
    private static final int COL_ORA_INIZIO = 6;
    private static final int COL_ORA_FINE = 7;
    private static final int COL_SERVIZI_EXTRA = 8;
    private static final int COL_CODICE_SCONTO = 9;
    private static final int COL_IMPORTO_TOTALE = 10;
    private static final int COL_STATO = 11;
    private static final int COL_TIMESTAMP = 12;
    private static final int MIN_COLUMNS = 13;

    private final Path prenotazioniFile;
    private final UtenteDAO utenteDAO;
    private final AulaStudioDAO aulaStudioDAO;
    private final CodiceScontoDAO codiceScontoDAO;

    public FsPrenotazioneDAO(Path dataDir, UtenteDAO utenteDAO,
                             AulaStudioDAO aulaStudioDAO, CodiceScontoDAO codiceScontoDAO) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.prenotazioniFile = dataDir.resolve(FILE_NAME);
        this.utenteDAO = Objects.requireNonNull(utenteDAO, "UtenteDAO non puo' essere null");
        this.aulaStudioDAO = Objects.requireNonNull(aulaStudioDAO, "AulaStudioDAO non puo' essere null");
        this.codiceScontoDAO = Objects.requireNonNull(codiceScontoDAO, "CodiceScontoDAO non puo' essere null");
    }

    @Override
    public Prenotazione findByCodice(String codiceUnivoco) {
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            return null;
        }
        String target = codiceUnivoco.trim().toUpperCase(Locale.ROOT);
        for (String[] row : CsvUtils.readRows(prenotazioniFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_CODICE_UNIVOCO].trim().equalsIgnoreCase(target)) {
                return hydratePrenotazione(row);
            }
        }
        return null;
    }

    @Override
    public List<Prenotazione> findByStudente(String matricola) {
        if (matricola == null || matricola.isBlank()) {
            return List.of();
        }
        String target = matricola.trim();
        List<Prenotazione> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(prenotazioniFile)) {
            if (row.length >= MIN_COLUMNS) {
                Prenotazione p = hydratePrenotazione(row);
                if (p.getStudente().haMatricola(target)) {
                    result.add(p);
                }
            }
        }
        return result;
    }

    @Override
    public List<Prenotazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        List<Prenotazione> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(prenotazioniFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_CODICE_AULA].trim().equalsIgnoreCase(target)) {
                result.add(hydratePrenotazione(row));
            }
        }
        return result;
    }

    @Override
    public void save(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione da salvare non puo' essere null");
        List<String[]> rows = CsvUtils.readRows(prenotazioniFile);
        String[] nuovaRiga = toRow(prenotazione);

        boolean updated = false;
        for (int i = 0; i < rows.size(); i++) {
            if (matchesPrenotazione(rows.get(i), prenotazione)) {
                rows.set(i, nuovaRiga);
                updated = true;
                break;
            }
        }
        if (!updated) {
            rows.add(nuovaRiga);
        }
        CsvUtils.writeRows(prenotazioniFile, HEADER, rows);
    }

    @Override
    public void updateStato(String codiceUnivoco, StatoPrenotazione nuovoStato) {
        Objects.requireNonNull(nuovoStato, "Il nuovo stato non puo' essere null");
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            return;
        }
        String target = codiceUnivoco.trim().toUpperCase(Locale.ROOT);
        List<String[]> rows = CsvUtils.readRows(prenotazioniFile);
        boolean modified = false;
        for (String[] row : rows) {
            if (row.length >= MIN_COLUMNS && row[COL_CODICE_UNIVOCO].trim().equalsIgnoreCase(target)) {
                row[COL_STATO] = nuovoStato.name();
                modified = true;
                break;
            }
        }
        if (modified) {
            CsvUtils.writeRows(prenotazioniFile, HEADER, rows);
        }
    }

    private static boolean matchesPrenotazione(String[] row, Prenotazione prenotazione) {
        if (row.length < MIN_COLUMNS) {
            return false;
        }
        if (prenotazione.getCodiceUnivoco() != null
                && row[COL_CODICE_UNIVOCO].trim().equalsIgnoreCase(prenotazione.getCodiceUnivoco())) {
            return true;
        }
        return row[COL_ID_BOZZA].trim().equalsIgnoreCase(prenotazione.getIdBozza());
    }

    private Prenotazione hydratePrenotazione(String[] row) {
        try {
            Studente studente = resolveStudente(row[COL_EMAIL_STUDENTE]);
            AulaStudio aula = resolveAula(row[COL_CODICE_AULA]);
            Postazione postazione = resolvePostazione(aula, row[COL_CODICE_POSTAZIONE]);
            FasciaOraria fascia = resolveFascia(aula, LocalTime.parse(row[COL_ORA_INIZIO].trim()),
                    LocalTime.parse(row[COL_ORA_FINE].trim()));
            List<ServizioExtra> servizi = resolveServiziExtra(aula, row[COL_SERVIZI_EXTRA]);
            CodiceSconto sconto = resolveCodiceSconto(row[COL_CODICE_SCONTO]);
            StatoPrenotazione stato = StatoPrenotazione.valueOf(row[COL_STATO].trim().toUpperCase(Locale.ROOT));

            Prenotazione prenotazione = Prenotazione.builder(
                            studente, aula, postazione, LocalDate.parse(row[COL_DATA_SESSIONE].trim()), fascia)
                    .idBozza(row[COL_ID_BOZZA])
                    .codiceUnivoco(row[COL_CODICE_UNIVOCO])
                    .serviziExtra(servizi)
                    .codiceSconto(sconto)
                    .importoTotale(Double.parseDouble(row[COL_IMPORTO_TOTALE].trim()))
                    .stato(stato)
                    .timestampCreazione(LocalDateTime.parse(row[COL_TIMESTAMP].trim()))
                    .build();

            aula.registraPrenotazione(prenotazione);
            if (stato == StatoPrenotazione.ATTIVA) {
                aula.registraOccupazionePostazione(postazione, prenotazione.getDataSessione(), fascia);
            }
            return prenotazione;
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Errore durante la ricostruzione della prenotazione CSV", e);
        }
    }

    private Studente resolveStudente(String email) {
        Utente utente = utenteDAO.findByEmail(email);
        if (utente instanceof Studente studente) {
            return studente;
        }
        throw new DAOException("Studente non trovato per la prenotazione CSV: " + email);
    }

    private AulaStudio resolveAula(String codiceAula) {
        AulaStudio aula = aulaStudioDAO.findByCodice(codiceAula);
        if (aula == null) {
            throw new DAOException("Aula studio non trovata per la prenotazione CSV: " + codiceAula);
        }
        return aula;
    }

    private static Postazione resolvePostazione(AulaStudio aula, String codicePostazione) {
        for (Postazione p : aula.getPostazioni()) {
            if (p.getCodicePostazione().equalsIgnoreCase(codicePostazione.trim())) {
                return p;
            }
        }
        throw new DAOException("Postazione " + codicePostazione + " non trovata nell'aula " + aula.getCodiceAula());
    }

    private static FasciaOraria resolveFascia(AulaStudio aula, LocalTime oraInizio, LocalTime oraFine) {
        for (FasciaOraria f : aula.getFasceOrarie()) {
            if (f.getOraInizio().equals(oraInizio) && f.getOraFine().equals(oraFine)) {
                return f;
            }
        }
        return new FasciaOraria(oraInizio, oraFine);
    }

    private static List<ServizioExtra> resolveServiziExtra(AulaStudio aula, String rawCodici) {
        List<String> codici = CsvUtils.splitList(rawCodici);
        List<ServizioExtra> result = new ArrayList<>();
        for (String codice : codici) {
            for (ServizioExtra s : aula.getServiziExtra()) {
                if (s.getCodiceServizio().equalsIgnoreCase(codice)) {
                    result.add(s);
                    break;
                }
            }
        }
        return result;
    }

    private CodiceSconto resolveCodiceSconto(String codice) {
        if (codice == null || codice.isBlank()) {
            return null;
        }
        return codiceScontoDAO.findByCodice(codice);
    }

    private static String[] toRow(Prenotazione p) {
        List<String> codiciServizi = p.getServiziExtra().stream()
                .map(ServizioExtra::getCodiceServizio)
                .toList();
        return new String[]{
                p.getIdBozza(),
                p.getCodiceUnivoco() != null ? p.getCodiceUnivoco() : "",
                p.getStudente().getEmail(),
                p.getAulaStudio().getCodiceAula(),
                p.getPostazione().getCodicePostazione(),
                p.getDataSessione().toString(),
                p.getFasciaOraria().getOraInizio().toString(),
                p.getFasciaOraria().getOraFine().toString(),
                CsvUtils.joinList(codiciServizi),
                p.getCodiceSconto() != null ? p.getCodiceSconto().getCodice() : "",
                Double.toString(p.getImportoTotale()),
                p.getStato().name(),
                p.getTimestampCreazione().toString()
        };
    }
}
