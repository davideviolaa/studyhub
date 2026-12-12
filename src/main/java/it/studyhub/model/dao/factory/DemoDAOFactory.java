package it.studyhub.model.dao.factory;

import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.demo.DemoAulaStudioDAO;
import it.studyhub.model.dao.demo.DemoCodiceScontoDAO;
import it.studyhub.model.dao.demo.DemoDataSeeder;
import it.studyhub.model.dao.demo.DemoPrenotazioneDAO;
import it.studyhub.model.dao.demo.DemoUtenteDAO;

/**
 * Concrete Factory della modalita' DEMO (persistenza in memoria pre-popolata).
 */
public class DemoDAOFactory extends DAOFactory {

    private final UtenteDAO utenteDAO;
    private final AulaStudioDAO aulaStudioDAO;
    private final PrenotazioneDAO prenotazioneDAO;
    private final CodiceScontoDAO codiceScontoDAO;

    public DemoDAOFactory() {
        this.utenteDAO = new DemoUtenteDAO();
        this.aulaStudioDAO = new DemoAulaStudioDAO();
        this.prenotazioneDAO = new DemoPrenotazioneDAO();
        this.codiceScontoDAO = new DemoCodiceScontoDAO();
        DemoDataSeeder.seed(this.utenteDAO, this.aulaStudioDAO, this.codiceScontoDAO);
    }

    @Override
    public UtenteDAO createUtenteDAO() {
        return utenteDAO;
    }

    @Override
    public AulaStudioDAO createAulaStudioDAO() {
        return aulaStudioDAO;
    }

    @Override
    public PrenotazioneDAO createPrenotazioneDAO() {
        return prenotazioneDAO;
    }

    @Override
    public CodiceScontoDAO createCodiceScontoDAO() {
        return codiceScontoDAO;
    }
}
