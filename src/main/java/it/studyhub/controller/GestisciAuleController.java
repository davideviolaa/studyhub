package it.studyhub.controller;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.controller.mapper.AulaStudioMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.enumerations.StatoPostazione;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;

import java.util.List;
import java.util.Locale;

/**
 * Controller applicativo stateless per il caso d'uso Gestisci Aule Studio (VOPC 08).
 */
public class GestisciAuleController {

    public List<AulaStudioBean> recuperaAuleGestite(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        return AulaStudioMapper.toBeanList(aulaDAO.findByGestore(gestore.getCodiceOperatore()));
    }

    public AulaStudioBean creaAulaStudio(String sessionId, AulaStudioBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        validaDatiAula(bean);

        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        if (aulaDAO.findByCodice(bean.getCodiceAula()) != null) {
            throw new ValidazioneException("Esiste gia' un'aula studio con codice: " + bean.getCodiceAula());
        }

        AulaStudio nuovaAula = new AulaStudio(
                bean.getCodiceAula(),
                bean.getNome(),
                bean.getIndirizzo(),
                bean.getCapienzaMassima(),
                bean.getTariffaOraria(),
                bean.getServiziInclusi(),
                true);
        gestore.registraAula(nuovaAula);
        aulaDAO.saveOrUpdate(nuovaAula);
        aulaDAO.associaGestore(gestore.getCodiceOperatore(), nuovaAula.getCodiceAula());
        return AulaStudioMapper.toBean(nuovaAula);
    }

    public AulaStudioBean modificaAulaStudio(String sessionId, AulaStudioBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        validaDatiAula(bean);

        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, bean.getCodiceAula(), aulaDAO);
        aula.aggiornaConfigurazione(
                bean.getNome(),
                bean.getIndirizzo(),
                bean.getCapienzaMassima(),
                bean.getTariffaOraria(),
                bean.getServiziInclusi());
        aulaDAO.saveOrUpdate(aula);
        return AulaStudioMapper.toBean(aula);
    }

    public void aggiungiOAggiornaPostazione(String sessionId, String codiceAula, PostazioneBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        if (bean == null || bean.codicePostazione() == null || bean.codicePostazione().isBlank()) {
            throw new ValidazioneException("Il codice postazione e' obbligatorio");
        }
        StatoPostazione stato = parseStatoPostazione(bean.stato());

        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, codiceAula, aulaDAO);
        aula.aggiungiOAggiornaPostazione(new Postazione(
                bean.codicePostazione(), bean.zona(), bean.dotazioneBase(), stato));
        aulaDAO.saveOrUpdate(aula);
    }

    public void aggiungiOAggiornaFasciaOraria(String sessionId, String codiceAula, FasciaOrariaBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        if (bean == null || bean.oraInizio() == null || bean.oraFine() == null
                || !bean.oraFine().isAfter(bean.oraInizio()) || bean.coefficienteTariffa() <= 0.0) {
            throw new ValidazioneException("Specificare una fascia oraria e un coefficiente tariffario validi");
        }

        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, codiceAula, aulaDAO);
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(
                bean.oraInizio(), bean.oraFine(), bean.coefficienteTariffa()));
        aulaDAO.saveOrUpdate(aula);
    }

    public void aggiungiOAggiornaServizioExtra(String sessionId, String codiceAula, ServizioExtraBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, ValidazioneException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        if (bean == null || bean.codiceServizio() == null || bean.codiceServizio().isBlank()
                || bean.nome() == null || bean.nome().isBlank() || bean.costoUnitario() < 0.0) {
            throw new ValidazioneException("Dati del servizio extra mancanti o non validi");
        }
        TipoTariffaServizio tipoTariffa = parseTipoTariffa(bean.tipoTariffa());

        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, codiceAula, aulaDAO);
        aula.aggiungiOAggiornaServizioExtra(new ServizioExtra(
                bean.codiceServizio(),
                bean.nome(),
                bean.descrizione(),
                bean.costoUnitario(),
                tipoTariffa,
                bean.disponibile()));
        aulaDAO.saveOrUpdate(aula);
    }

    public void disattivaAulaStudio(String sessionId, String codiceAula)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Gestore gestore = SessionHelper.requireGestore(sessionId);
        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        AulaStudio aula = SessionHelper.requireAulaGestita(gestore, codiceAula, aulaDAO);
        aula.disattiva();
        aulaDAO.saveOrUpdate(aula);
    }

    private static void validaDatiAula(AulaStudioBean bean) throws ValidazioneException {
        if (bean == null) {
            throw new ValidazioneException("I dati dell'aula studio sono obbligatori");
        }
        if (bean.getCodiceAula() == null || bean.getCodiceAula().isBlank()
                || bean.getNome() == null || bean.getNome().isBlank()
                || bean.getIndirizzo() == null || bean.getIndirizzo().isBlank()) {
            throw new ValidazioneException("Codice aula, nome e indirizzo sono obbligatori");
        }
        if (bean.getCapienzaMassima() <= 0 || bean.getTariffaOraria() < 0.0) {
            throw new ValidazioneException("Capienza positiva e tariffa non negativa sono obbligatorie");
        }
    }

    private static StatoPostazione parseStatoPostazione(String rawStato) throws ValidazioneException {
        if (rawStato == null || rawStato.isBlank()) {
            return StatoPostazione.DISPONIBILE;
        }
        try {
            return StatoPostazione.valueOf(rawStato.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException("Stato postazione non valido: " + rawStato, e);
        }
    }

    private static TipoTariffaServizio parseTipoTariffa(String rawTipo) throws ValidazioneException {
        if (rawTipo == null || rawTipo.isBlank()) {
            throw new ValidazioneException("Il tipo tariffa del servizio extra e' obbligatorio");
        }
        try {
            return TipoTariffaServizio.valueOf(rawTipo.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidazioneException("Tipo tariffa servizio non valido: " + rawTipo, e);
        }
    }
}
