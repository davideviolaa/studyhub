package it.studyhub.model.dao.factory;

import it.studyhub.config.AppConfig;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.fs.FsAulaStudioDAO;
import it.studyhub.model.dao.fs.FsCodiceScontoDAO;
import it.studyhub.model.dao.fs.FsComunicazioneDAO;
import it.studyhub.model.dao.fs.FsPrenotazioneDAO;
import it.studyhub.model.dao.fs.FsRecensioneDAO;
import it.studyhub.model.dao.fs.FsUtenteDAO;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Concrete Factory della modalita' FILESYSTEM (persistenza su file CSV).
 */
public class FileSystemDAOFactory extends DAOFactory {

    private final Path dataDir;

    public FileSystemDAOFactory() {
        this(Path.of(AppConfig.getInstance().getFsDataDir()));
    }

    public FileSystemDAOFactory(Path dataDir) {
        this.dataDir = Objects.requireNonNull(dataDir, "La directory dati FileSystem non puo' essere null");
    }

    @Override
    public UtenteDAO createUtenteDAO() {
        return new FsUtenteDAO(dataDir);
    }

    @Override
    public AulaStudioDAO createAulaStudioDAO() {
        return new FsAulaStudioDAO(dataDir);
    }

    @Override
    public PrenotazioneDAO createPrenotazioneDAO() {
        return new FsPrenotazioneDAO(dataDir, createUtenteDAO(), createAulaStudioDAO(), createCodiceScontoDAO());
    }

    @Override
    public CodiceScontoDAO createCodiceScontoDAO() {
        return new FsCodiceScontoDAO(dataDir);
    }

    @Override
    public RecensioneDAO createRecensioneDAO() {
        return new FsRecensioneDAO(dataDir, createPrenotazioneDAO());
    }

    @Override
    public ComunicazioneDAO createComunicazioneDAO() {
        return new FsComunicazioneDAO(dataDir, createUtenteDAO(), createAulaStudioDAO());
    }
}
