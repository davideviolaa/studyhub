package it.studyhub.controller;

import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.CodiceScontoNonValidoException;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Studente;
import it.studyhub.session.Sessione;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Controller applicativo stateless per il caso d'uso Applica Codice Sconto
 * (VOPC 05, estensione di Prenota Postazione).
 */
public class ApplicaCodiceScontoController {

    public PrenotazioneBean validaEApplicaCodice(String sessionId, String codiceInserito)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, CodiceScontoNonValidoException {
        Sessione sessione = SessionHelper.requireSessione(sessionId);
        Studente studente = SessionHelper.requireStudente(sessionId);

        Prenotazione bozza = sessione.getBozzaPrenotazione();
        if (bozza == null || !bozza.isModificabile()) {
            throw new OperazioneNonConsentitaException(
                    "Nessuna bozza provvisoria attiva su cui applicare un codice sconto");
        }
        if (codiceInserito == null || codiceInserito.isBlank()) {
            throw new CodiceScontoNonValidoException("Inserire un codice sconto valido");
        }

        CodiceScontoDAO codiceScontoDAO = DAOFactory.getInstance().createCodiceScontoDAO();
        CodiceSconto codiceSconto = codiceScontoDAO.findByCodice(codiceInserito);
        LocalDate oggi = LocalDate.now(ZoneId.systemDefault());
        if (codiceSconto == null || !codiceSconto.isValidoPer(oggi, studente)) {
            throw new CodiceScontoNonValidoException(
                    "Codice sconto inesistente, scaduto, gia' utilizzato o non applicabile alla tua universita'");
        }

        bozza.applicaCodiceSconto(codiceSconto);
        return PrenotazioneMapper.toBean(bozza);
    }
}
