package it.studyhub.model.dao.factory;

import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.jdbc.DBConnectionManager;
import it.studyhub.model.dao.jdbc.JdbcAulaStudioDAO;
import it.studyhub.model.dao.jdbc.JdbcCodiceScontoDAO;
import it.studyhub.model.dao.jdbc.JdbcComunicazioneDAO;
import it.studyhub.model.dao.jdbc.JdbcPrenotazioneDAO;
import it.studyhub.model.dao.jdbc.JdbcRecensioneDAO;
import it.studyhub.model.dao.jdbc.JdbcUtenteDAO;

/**
 * Concrete Factory della modalita' JDBC (persistenza su database relazionale).
 */
public class JdbcDAOFactory extends DAOFactory {

    private final DBConnectionManager connectionManager;

    public JdbcDAOFactory() {
        this.connectionManager = DBConnectionManager.getInstance();
    }

    @Override
    public UtenteDAO createUtenteDAO() {
        return new JdbcUtenteDAO(connectionManager);
    }

    @Override
    public AulaStudioDAO createAulaStudioDAO() {
        return new JdbcAulaStudioDAO(connectionManager);
    }

    @Override
    public PrenotazioneDAO createPrenotazioneDAO() {
        return new JdbcPrenotazioneDAO(
                connectionManager, createUtenteDAO(), createAulaStudioDAO(), createCodiceScontoDAO());
    }

    @Override
    public CodiceScontoDAO createCodiceScontoDAO() {
        return new JdbcCodiceScontoDAO(connectionManager);
    }

    @Override
    public RecensioneDAO createRecensioneDAO() {
        return new JdbcRecensioneDAO(connectionManager, createPrenotazioneDAO());
    }

    @Override
    public ComunicazioneDAO createComunicazioneDAO() {
        return new JdbcComunicazioneDAO(connectionManager, createUtenteDAO(), createAulaStudioDAO());
    }
}
