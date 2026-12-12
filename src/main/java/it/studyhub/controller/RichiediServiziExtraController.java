package it.studyhub.controller;

import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.controller.mapper.AulaStudioMapper;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.session.Sessione;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller applicativo stateless per il caso d'uso Richiedi Servizi Extra
 * (VOPC 04, estensione di Prenota Postazione).
 */
public class RichiediServiziExtraController {

    public List<ServizioExtraBean> recuperaServiziDisponibili(String sessionId, String codiceAula)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        SessionHelper.requireStudente(sessionId);
        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = aulaDAO.findByCodice(codiceAula);
        if (aula == null || !aula.isAttiva()) {
            throw new OperazioneNonConsentitaException("Aula studio non trovata o non attiva: " + codiceAula);
        }
        return aula.recuperaServiziExtraDisponibili().stream()
                .map(AulaStudioMapper::toServizioExtraBean)
                .toList();
    }

    public PrenotazioneBean aggiungiServiziAPrenotazione(String sessionId, List<String> codiciServiziSelezionati)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Sessione sessione = SessionHelper.requireSessione(sessionId);
        SessionHelper.requireStudente(sessionId);

        Prenotazione bozza = sessione.getBozzaPrenotazione();
        if (bozza == null || !bozza.isModificabile()) {
            throw new OperazioneNonConsentitaException(
                    "Nessuna bozza provvisoria attiva a cui associare servizi extra");
        }

        AulaStudio aula = DAOFactory.getInstance().createAulaStudioDAO()
                .findByCodice(bozza.getAulaStudio().getCodiceAula());
        if (aula == null) {
            throw new OperazioneNonConsentitaException("Aula studio associata alla bozza non trovata");
        }

        List<ServizioExtra> serviziDaApplicare = new ArrayList<>();
        if (codiciServiziSelezionati != null) {
            for (String codiceServizio : codiciServiziSelezionati) {
                serviziDaApplicare.add(trovaServizioDisponibile(aula, codiceServizio));
            }
        }

        CodiceSconto scontoPrecedente = bozza.getCodiceSconto();
        bozza.azzeraPersonalizzazioni();
        for (ServizioExtra servizio : serviziDaApplicare) {
            bozza.applicaServizioExtra(servizio);
        }
        if (scontoPrecedente != null) {
            bozza.applicaCodiceSconto(scontoPrecedente);
        }
        return PrenotazioneMapper.toBean(bozza);
    }

    private static ServizioExtra trovaServizioDisponibile(AulaStudio aula, String codiceServizio)
            throws OperazioneNonConsentitaException {
        if (codiceServizio == null || codiceServizio.isBlank()) {
            throw new OperazioneNonConsentitaException("Codice servizio extra non valido");
        }
        for (ServizioExtra servizio : aula.getServiziExtra()) {
            if (servizio.getCodiceServizio().equalsIgnoreCase(codiceServizio.trim())) {
                if (!servizio.isDisponibile()) {
                    throw new OperazioneNonConsentitaException(
                            "Il servizio extra selezionato non e' disponibile: " + servizio.getNome());
                }
                return servizio;
            }
        }
        throw new OperazioneNonConsentitaException("Servizio extra inesistente per questa aula: " + codiceServizio);
    }
}
