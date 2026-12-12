package it.studyhub.controller;

import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import it.studyhub.session.SessionManager;
import it.studyhub.session.Sessione;

import java.util.List;

/**
 * Helper package-private per i Controller applicativi: centralizza validazione
 * della sessione, controllo ruolo (RBAC) e sincronizzazione delle occupazioni.
 */
final class SessionHelper {

    private SessionHelper() {
        // Classe utility
    }

    static Sessione requireSessione(String sessionId) throws SessioneNonValidaException {
        Sessione sessione = SessionManager.getInstance().getSessione(sessionId);
        if (sessione == null) {
            throw new SessioneNonValidaException("Sessione non valida o scaduta: effettuare nuovamente il login");
        }
        return sessione;
    }

    static Studente requireStudente(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Sessione sessione = requireSessione(sessionId);
        if (sessione.getUtente() instanceof Studente studente) {
            return studente;
        }
        throw new OperazioneNonConsentitaException("Operazione riservata agli utenti con ruolo Studente");
    }

    static Gestore requireGestore(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Sessione sessione = requireSessione(sessionId);
        if (sessione.getUtente() instanceof Gestore gestore) {
            return gestore;
        }
        throw new OperazioneNonConsentitaException("Operazione riservata agli utenti con ruolo Gestore");
    }

    static AulaStudio requireAulaGestita(Gestore gestore, String codiceAula, AulaStudioDAO aulaDAO)
            throws OperazioneNonConsentitaException {
        if (codiceAula == null || codiceAula.isBlank()) {
            throw new OperazioneNonConsentitaException("Il codice aula studio e' obbligatorio");
        }
        List<AulaStudio> gestite = aulaDAO.findByGestore(gestore.getCodiceOperatore());
        for (AulaStudio aula : gestite) {
            if (aula.getCodiceAula().equalsIgnoreCase(codiceAula.trim())) {
                return aula;
            }
        }
        throw new OperazioneNonConsentitaException(
                "Il gestore non e' autorizzato a operare sull'aula: " + codiceAula);
    }

    static void sincronizzaOccupazioniAula(AulaStudio aula, PrenotazioneDAO prenotazioneDAO) {
        List<Prenotazione> prenotazioni = prenotazioneDAO.findByAula(aula.getCodiceAula());
        for (Prenotazione prenotazione : prenotazioni) {
            aula.registraPrenotazione(prenotazione);
            if (prenotazione.getStato() == StatoPrenotazione.ATTIVA
                    && aula.verificaAppartenenzaPostazione(prenotazione.getPostazione())) {
                aula.registraOccupazionePostazione(
                        prenotazione.getPostazione(),
                        prenotazione.getDataSessione(),
                        prenotazione.getFasciaOraria());
            }
        }
    }
}
