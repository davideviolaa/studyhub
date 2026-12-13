package it.studyhub.controller;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.boundary.external.APIPagamentoBoundary;
import it.studyhub.boundary.external.SimulatedPagamentoBoundary;
import it.studyhub.controller.mapper.AulaStudioMapper;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.PagamentoException;
import it.studyhub.exception.PostazioneNonDisponibileException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.exception.ValidazioneException;
import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Studente;
import it.studyhub.observer.EventoPrenotazione;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.observer.TipoEvento;
import it.studyhub.session.Sessione;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

/**
 * Controller applicativo stateless per il caso d'uso principale Prenota Postazione
 * (VOPC 03, Sequence Diagram e State Diagram), integrato con DAOFactory, Decorator e Observer.
 */
public class PrenotaPostazioneController {

    private final APIPagamentoBoundary pagamentoBoundary;

    public PrenotaPostazioneController() {
        this(new SimulatedPagamentoBoundary());
    }

    public PrenotaPostazioneController(APIPagamentoBoundary pagamentoBoundary) {
        this.pagamentoBoundary = Objects.requireNonNull(
                pagamentoBoundary, "APIPagamentoBoundary non puo' essere null");
    }

    public List<AulaStudioBean> recuperaAuleDisponibili(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        SessionHelper.requireStudente(sessionId);
        AulaStudioDAO aulaDAO = DAOFactory.getInstance().createAulaStudioDAO();
        return AulaStudioMapper.toBeanList(aulaDAO.findAllAttive());
    }

    public PrenotazioneBean verificaDisponibilitaEPreparaRiepilogo(String sessionId, PrenotazioneBean bean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException,
            ValidazioneException, PostazioneNonDisponibileException {
        return verificaDisponibilitaEPreparaRiepilogo(sessionId, bean, LocalDateTime.now(ZoneId.systemDefault()));
    }

    public PrenotazioneBean verificaDisponibilitaEPreparaRiepilogo(
            String sessionId, PrenotazioneBean bean, LocalDateTime istanteCorrente)
            throws SessioneNonValidaException, OperazioneNonConsentitaException,
            ValidazioneException, PostazioneNonDisponibileException {
        Sessione sessione = SessionHelper.requireSessione(sessionId);
        Studente studente = SessionHelper.requireStudente(sessionId);
        if (bean == null) {
            throw new ValidazioneException("I parametri della prenotazione sono obbligatori");
        }
        bean.validaParametriSelezione();
        LocalDateTime riferimento = istanteCorrente != null
                ? istanteCorrente
                : LocalDateTime.now(ZoneId.systemDefault());
        if (bean.getDataSessione().isBefore(riferimento.toLocalDate())) {
            throw new ValidazioneException("Non e' possibile prenotare una sessione in una data passata");
        }
        LocalDateTime fineSessione = LocalDateTime.of(bean.getDataSessione(), bean.getOraFine());
        if (!fineSessione.isAfter(riferimento)) {
            throw new ValidazioneException(
                    "La fascia oraria selezionata per oggi e' gia' terminata: scegli una fascia successiva o un'altra data");
        }

        DAOFactory factory = DAOFactory.getInstance();
        AulaStudio aula = caricaAulaAttiva(factory.createAulaStudioDAO(), bean.getCodiceAula());
        SessionHelper.sincronizzaOccupazioniAula(aula, factory.createPrenotazioneDAO());

        FasciaOraria fascia = trovaFasciaOraria(aula, bean);
        Postazione postazioneLibera = aula.trovaPostazioneLibera(bean.getDataSessione(), fascia);
        if (postazioneLibera == null) {
            throw new PostazioneNonDisponibileException(
                    "Nessuna postazione disponibile nell'aula " + aula.getNome()
                            + " per la data e fascia selezionate");
        }

        Prenotazione bozza = new Prenotazione(studente, aula, postazioneLibera, bean.getDataSessione(), fascia);
        sessione.setBozzaPrenotazione(bozza);
        return PrenotazioneMapper.toBean(bozza);
    }

    public PrenotazioneBean finalizzaPrenotazione(String sessionId, PagamentoBean pagamentoBean)
            throws SessioneNonValidaException, OperazioneNonConsentitaException,
            PostazioneNonDisponibileException, PagamentoException {
        Sessione sessione = SessionHelper.requireSessione(sessionId);
        SessionHelper.requireStudente(sessionId);

        Prenotazione bozza = sessione.getBozzaPrenotazione();
        if (bozza == null || !bozza.isModificabile()) {
            throw new OperazioneNonConsentitaException("Nessuna bozza di prenotazione attiva da confermare");
        }

        DAOFactory factory = DAOFactory.getInstance();
        AulaStudioDAO aulaDAO = factory.createAulaStudioDAO();
        PrenotazioneDAO prenotazioneDAO = factory.createPrenotazioneDAO();
        CodiceScontoDAO codiceScontoDAO = factory.createCodiceScontoDAO();

        AulaStudio aulaAggiornata = caricaAulaAttiva(aulaDAO, bozza.getAulaStudio().getCodiceAula());
        SessionHelper.sincronizzaOccupazioniAula(aulaAggiornata, prenotazioneDAO);
        if (!aulaAggiornata.verificaDisponibilita(bozza.getDataSessione(), bozza.getFasciaOraria())) {
            throw new PostazioneNonDisponibileException(
                    "La postazione selezionata non e' piu' disponibile: selezionare un'altra fascia");
        }

        double importoFinale = bozza.calcolaImportoTotale();
        if (importoFinale > 0.0) {
            elaboraPagamentoFinale(bozza.getIdBozza(), importoFinale, pagamentoBean);
        }

        String codiceUnivoco = bozza.attivaEGeneraCodice();
        bozza.getAulaStudio().registraOccupazionePostazione(
                bozza.getPostazione(), bozza.getDataSessione(), bozza.getFasciaOraria());
        prenotazioneDAO.save(bozza);

        if (bozza.getCodiceSconto() != null) {
            bozza.getCodiceSconto().segnaComeUtilizzato();
            codiceScontoDAO.markAsUsed(bozza.getCodiceSconto().getCodice());
        }

        sessione.pulisciBozzaPrenotazione();

        EventoPrenotazione evento = new EventoPrenotazione(
                codiceUnivoco,
                bozza.getAulaStudio().getCodiceAula(),
                bozza.getStudente().getEmailContatto(),
                TipoEvento.PRENOTAZIONE_CREATA,
                bozza.getImportoTotale(),
                LocalDateTime.now(ZoneId.systemDefault()));
        PrenotazioneEventManager.getInstance().pubblicaEvento(evento);

        return PrenotazioneMapper.toBean(bozza);
    }

    public void annullaProcedura(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Sessione sessione = SessionHelper.requireSessione(sessionId);
        SessionHelper.requireStudente(sessionId);
        sessione.pulisciBozzaPrenotazione();
    }

    private void elaboraPagamentoFinale(String idBozza, double importoFinale, PagamentoBean pagamentoBean)
            throws PagamentoException {
        if (pagamentoBean == null) {
            throw new PagamentoException("Dati di pagamento obbligatori per importi superiori a zero");
        }
        PagamentoBean richiesta = new PagamentoBean(
                idBozza,
                importoFinale,
                pagamentoBean.metodoPagamento(),
                pagamentoBean.tokenTransazione());
        boolean autorizzato = pagamentoBoundary.elaboraPagamento(richiesta);
        if (!autorizzato) {
            throw new PagamentoException("Pagamento non autorizzato dal sistema esterno");
        }
    }

    private static AulaStudio caricaAulaAttiva(AulaStudioDAO aulaDAO, String codiceAula)
            throws PostazioneNonDisponibileException {
        AulaStudio aula = aulaDAO.findByCodice(codiceAula);
        if (aula == null || !aula.isAttiva()) {
            throw new PostazioneNonDisponibileException("L'aula studio selezionata non e' attiva o non esiste");
        }
        return aula;
    }

    private static FasciaOraria trovaFasciaOraria(AulaStudio aula, PrenotazioneBean bean)
            throws ValidazioneException {
        for (FasciaOraria fascia : aula.getFasceOrarie()) {
            if (fascia.getOraInizio().equals(bean.getOraInizio())
                    && fascia.getOraFine().equals(bean.getOraFine())) {
                return fascia;
            }
        }
        throw new ValidazioneException("La fascia oraria selezionata non e' configurata per questa aula studio");
    }
}
