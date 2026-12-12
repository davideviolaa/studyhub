package it.studyhub.controller;

import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Prenotazione;

import java.util.List;

/**
 * Controller applicativo stateless per il caso d'uso Monitora Prenotazioni (VOPC 10).
 */
public class MonitoraPrenotazioniController {

    public List<DettaglioPrenotazioneBean> recuperaPrenotazioniPerSede(String sessionId, String codiceAula)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        DAOFactory factory = DAOFactory.getInstance();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        PrenotazioneDAO prenotazioneDAO = factory.createPrenotazioneDAO();

        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, codiceAula, aulaDAO);
        List<Prenotazione> prenotazioni = prenotazioneDAO.findByAula(aula.getCodiceAula());
        for (Prenotazione prenotazione : prenotazioni) {
            aula.registraPrenotazione(prenotazione);
        }
        return PrenotazioneMapper.toDettaglioList(aula.recuperaPrenotazioniCronologiche());
    }
}
