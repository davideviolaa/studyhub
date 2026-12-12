package it.studyhub.controller;

import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.NotificaEmailBean;
import it.studyhub.boundary.external.APIEmailBoundary;
import it.studyhub.boundary.external.SimulatedEmailBoundary;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.ComunicazioneDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Comunicazione;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Studente;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

/**
 * Controller applicativo stateless per il caso d'uso Invia Comunicazioni Globali (VOPC 09).
 */
public class InviaComunicazioniController {

    private final APIEmailBoundary emailBoundary;

    public InviaComunicazioniController() {
        this(new SimulatedEmailBoundary());
    }

    public InviaComunicazioniController(APIEmailBoundary emailBoundary) {
        this.emailBoundary = Objects.requireNonNull(emailBoundary, "APIEmailBoundary non puo' essere null");
    }

    public int pubblicaEInviaComunicazione(String sessionId, ComunicazioneBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        if (bean == null) {
            throw new ValidazioneException("I dati della comunicazione sono obbligatori");
        }
        bean.validaSintassi();

        DAOFactory factory = DAOFactory.getInstance();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        ComunicazioneDAO comunicazioneDAO = factory.createComunicazioneDAO();
        UtenteDAO utenteDAO = factory.createUtenteDAO();

        AulaStudio aulaDestinataria = null;
        if (bean.codiceAula() != null && !bean.codiceAula().isBlank()) {
            aulaDestinataria = SessionHelper.requireAulaGestita(gestore, bean.codiceAula(), aulaDAO);
        }

        Comunicazione comunicazione = new Comunicazione(
                bean.oggetto(),
                bean.testoMessaggio(),
                bean.tipologiaAvviso(),
                LocalDateTime.now(ZoneId.systemDefault()),
                gestore,
                aulaDestinataria);
        comunicazioneDAO.save(comunicazione);

        String corpo = comunicazione.formattaTestoNotifica();
        String riferimento = aulaDestinataria != null ? aulaDestinataria.getCodiceAula() : "GLOBALE";
        int destinatariGestiti = 0;

        for (Studente studente : utenteDAO.findAllStudenti()) {
            if (studente.isAttivo()) {
                NotificaEmailBean notifica = new NotificaEmailBean(
                        studente.getEmailContatto(),
                        comunicazione.getOggetto(),
                        corpo,
                        riferimento);
                if (!emailBoundary.inviaAvvisoGlobale(notifica)) {
                    emailBoundary.accodaNotificaEmail(notifica);
                }
                destinatariGestiti++;
            }
        }
        return destinatariGestiti;
    }

    public List<ComunicazioneBean> recuperaComunicazioni(String sessionId) throws SessioneNonValidaException {
        SessionHelper.requireSessione(sessionId);
        return DAOFactory.getInstance().createComunicazioneDAO().findAll().stream()
                .map(c -> new ComunicazioneBean(
                        c.getAulaDestinataria() != null ? c.getAulaDestinataria().getCodiceAula() : null,
                        c.getOggetto(),
                        c.getTestoMessaggio(),
                        c.getTipologiaAvviso()))
                .toList();
    }
}
