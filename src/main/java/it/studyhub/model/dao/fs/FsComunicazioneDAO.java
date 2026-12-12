package it.studyhub.model.dao.fs;

import it.studyhub.exception.DAOException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Comunicazione;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Utente;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Implementazione FileSystem (CSV) di ComunicazioneDAO.
 */
public class FsComunicazioneDAO implements ComunicazioneDAO {

    private static final String FILE_NAME = "comunicazioni.csv";
    private static final String HEADER = "emailMittente;codiceAula;tipologiaAvviso;oggetto;testoMessaggio;dataInvio";

    private static final int COL_MITTENTE = 0;
    private static final int COL_AULA = 1;
    private static final int COL_TIPOLOGIA = 2;
    private static final int COL_OGGETTO = 3;
    private static final int COL_TESTO = 4;
    private static final int COL_DATA_INVIO = 5;
    private static final int MIN_COLUMNS = 6;

    private final Path comunicazioniFile;
    private final UtenteDAO utenteDAO;
    private final AulaStudioDAO aulaStudioDAO;

    public FsComunicazioneDAO(Path dataDir, UtenteDAO utenteDAO, AulaStudioDAO aulaStudioDAO) {
        Objects.requireNonNull(dataDir, "La directory dati non puo' essere null");
        this.comunicazioniFile = dataDir.resolve(FILE_NAME);
        this.utenteDAO = Objects.requireNonNull(utenteDAO, "UtenteDAO non puo' essere null");
        this.aulaStudioDAO = Objects.requireNonNull(aulaStudioDAO, "AulaStudioDAO non puo' essere null");
    }

    @Override
    public void save(Comunicazione comunicazione) {
        Objects.requireNonNull(comunicazione, "La comunicazione da salvare non puo' essere null");
        List<String[]> rows = CsvUtils.readRows(comunicazioniFile);
        String codiceAula = comunicazione.getAulaDestinataria() != null
                ? comunicazione.getAulaDestinataria().getCodiceAula()
                : "";
        String[] nuovaRiga = {
                comunicazione.getMittente().getEmail(),
                codiceAula,
                comunicazione.getTipologiaAvviso(),
                comunicazione.getOggetto(),
                comunicazione.getTestoMessaggio(),
                comunicazione.getDataInvio().toString()
        };
        rows.add(nuovaRiga);
        CsvUtils.writeRows(comunicazioniFile, HEADER, rows);
    }

    @Override
    public List<Comunicazione> findAll() {
        List<Comunicazione> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(comunicazioniFile)) {
            if (row.length >= MIN_COLUMNS) {
                result.add(hydrateComunicazione(row));
            }
        }
        return result;
    }

    @Override
    public List<Comunicazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        List<Comunicazione> result = new ArrayList<>();
        for (String[] row : CsvUtils.readRows(comunicazioniFile)) {
            if (row.length >= MIN_COLUMNS && row[COL_AULA].trim().equalsIgnoreCase(target)) {
                result.add(hydrateComunicazione(row));
            }
        }
        return result;
    }

    private Comunicazione hydrateComunicazione(String[] row) {
        try {
            Utente utente = utenteDAO.findByEmail(row[COL_MITTENTE]);
            if (!(utente instanceof Gestore mittente)) {
                throw new DAOException("Gestore mittente non trovato per la comunicazione CSV: " + row[COL_MITTENTE]);
            }
            AulaStudio aula = row[COL_AULA].isBlank() ? null : aulaStudioDAO.findByCodice(row[COL_AULA]);
            return new Comunicazione(
                    row[COL_OGGETTO],
                    row[COL_TESTO],
                    row[COL_TIPOLOGIA],
                    LocalDateTime.parse(row[COL_DATA_INVIO].trim()),
                    mittente,
                    aula
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Errore di parsing della comunicazione CSV", e);
        }
    }
}
