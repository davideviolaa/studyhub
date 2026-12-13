package it.studyhub.controller;

import it.studyhub.bean.CheckInBean;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import it.studyhub.observer.EventoPrenotazione;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.observer.TipoEvento;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Controller applicativo stateless per il caso d'uso Valida Check-In (VOPC 11).
 */
public class ValidaCheckInController {

    public CheckInBean verificaEValidaCheckIn(String sessionId, String codiceUnivoco)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        return verificaEValidaCheckIn(sessionId, codiceUnivoco, LocalDateTime.now(ZoneId.systemDefault()));
    }

    public CheckInBean verificaEValidaCheckIn(String sessionId, String codiceUnivoco, LocalDateTime istanteCorrente)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            throw new OperazioneNonConsentitaException("Inserire un codice prenotazione valido per il check-in");
        }

        DAOFactory factory = DAOFactory.getInstance();
        PrenotazioneDAO prenotazioneDAO = factory.createPrenotazioneDAO();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();

        Prenotazione prenotazione = prenotazioneDAO.findByCodice(codiceUnivoco);
        if (prenotazione == null) {
            throw new OperazioneNonConsentitaException("Nessuna prenotazione trovata per il codice: " + codiceUnivoco);
        }

        AulaStudio aula = SessionHelper.requireAulaGestita(
                gestore, prenotazione.getAulaStudio().getCodiceAula(), aulaDAO);
        if (!aula.isAttiva() || !aula.verificaAppartenenzaPostazione(prenotazione.getPostazione())) {
            throw new OperazioneNonConsentitaException(
                    "L'aula o la postazione associata alla prenotazione non risulta piu' attiva");
        }

        LocalDateTime riferimento = istanteCorrente != null
                ? istanteCorrente
                : LocalDateTime.now(ZoneId.systemDefault());
        if (!prenotazione.validaIngresso(riferimento)) {
            String motivo = prenotazione.getStato() == StatoPrenotazione.ATTIVA
                    ? "sessione gia' terminata (" + prenotazione.getDataSessione()
                            + " " + prenotazione.getFasciaOraria().formattaIntervallo() + ")"
                    : "stato attuale " + prenotazione.getStato();
            throw new OperazioneNonConsentitaException("Check-in rifiutato: " + motivo);
        }

        prenotazioneDAO.updateStato(prenotazione.getCodiceUnivoco(), StatoPrenotazione.COMPLETATA);

        EventoPrenotazione evento = new EventoPrenotazione(
                prenotazione.getCodiceUnivoco(),
                aula.getCodiceAula(),
                prenotazione.getStudente().getEmailContatto(),
                TipoEvento.CHECKIN_VALIDATO,
                prenotazione.getImportoTotale(),
                riferimento);
        PrenotazioneEventManager.getInstance().pubblicaEvento(evento);

        return PrenotazioneMapper.toCheckInBean(prenotazione, true);
    }
}
