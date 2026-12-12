package it.studyhub.controller;

import it.studyhub.bean.RecensioneBean;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.RecensioneDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Recensione;
import it.studyhub.model.domain.Studente;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Controller applicativo stateless per il caso d'uso Inserisci Recensione (VOPC 07).
 */
public class InserisciRecensioneController {

    public void pubblicaRecensione(String sessionId, RecensioneBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Studente studente = SessionHelper.requireStudente(sessionId);
        if (bean == null) {
            throw new ValidazioneException("I dati della recensione sono obbligatori");
        }
        bean.validaSintassi();

        DAOFactory factory = DAOFactory.getInstance();
        PrenotazioneDAO prenotazioneDAO = factory.createPrenotazioneDAO();
        RecensioneDAO recensioneDAO = factory.createRecensioneDAO();

        Prenotazione prenotazione = prenotazioneDAO.findByCodice(bean.codicePrenotazione());
        if (!verificaSessioneUsufruita(prenotazione, studente)) {
            throw new OperazioneNonConsentitaException(
                    "Puoi recensire solo sessioni completate appartenenti al tuo account");
        }
        if (recensioneDAO.existsByPrenotazione(prenotazione.getCodiceUnivoco())) {
            throw new OperazioneNonConsentitaException(
                    "Hai gia' pubblicato una recensione per la prenotazione " + prenotazione.getCodiceUnivoco());
        }

        Recensione recensione = new Recensione(
                bean.punteggio(),
                bean.commento(),
                LocalDate.now(ZoneId.systemDefault()),
                studente,
                prenotazione.getAulaStudio(),
                prenotazione);
        prenotazione.getAulaStudio().aggiungiRecensione(recensione);
        recensioneDAO.save(recensione);
    }

    public List<RecensioneBean> recuperaRecensioniAula(String sessionId, String codiceAula)
            throws SessioneNonValidaException {
        SessionHelper.requireSessione(sessionId);
        RecensioneDAO recensioneDAO = DAOFactory.getInstance().createRecensioneDAO();
        return recensioneDAO.findByAula(codiceAula).stream()
                .map(r -> new RecensioneBean(
                        r.getPrenotazione().getCodiceUnivoco(),
                        r.getPunteggio(),
                        r.getCommento()))
                .toList();
    }

    private static boolean verificaSessioneUsufruita(Prenotazione prenotazione, Studente studente) {
        return studente.haUsufruitoDi(prenotazione);
    }
}
