package it.studyhub.controller;

import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.boundary.external.APIPagamentoBoundary;
import it.studyhub.boundary.external.SimulatedPagamentoBoundary;
import it.studyhub.controller.mapper.PrenotazioneMapper;
import it.studyhub.exception.OperazioneNonConsentitaException;
import it.studyhub.exception.PagamentoException;
import it.studyhub.exception.SessioneNonValidaException;
import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.dao.factory.DAOFactory;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;
import it.studyhub.observer.EventoPrenotazione;
import it.studyhub.observer.PrenotazioneEventManager;
import it.studyhub.observer.TipoEvento;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Controller applicativo stateless per il caso d'uso Gestisci Prenotazioni (VOPC 06):
 * consultazione prenotazioni attive/storico, dettaglio codice e cancellazione con storno.
 */
public class GestisciPrenotazioniController {

    private final APIPagamentoBoundary pagamentoBoundary;

    public GestisciPrenotazioniController() {
        this(new SimulatedPagamentoBoundary());
    }

    public GestisciPrenotazioniController(APIPagamentoBoundary pagamentoBoundary) {
        this.pagamentoBoundary = Objects.requireNonNull(
                pagamentoBoundary, "APIPagamentoBoundary non puo' essere null");
    }

    public List<DettaglioPrenotazioneBean> recuperaPrenotazioniAttive(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Studente studente = SessionHelper.requireStudente(sessionId);
        List<Prenotazione> attive = DAOFactory.getInstance().createPrenotazioneDAO()
                .findByStudente(studente.getMatricola()).stream()
                .filter(p -> p.verificaStato(StatoPrenotazione.ATTIVA))
                .sorted(Comparator.comparing(Prenotazione::getDataSessione)
                        .thenComparing(p -> p.getFasciaOraria().getOraInizio()))
                .toList();
        return PrenotazioneMapper.toDettaglioList(attive);
    }

    public List<DettaglioPrenotazioneBean> recuperaStoricoPrenotazioni(String sessionId)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Studente studente = SessionHelper.requireStudente(sessionId);
        List<Prenotazione> storico = DAOFactory.getInstance().createPrenotazioneDAO()
                .findByStudente(studente.getMatricola()).stream()
                .filter(p -> !p.verificaStato(StatoPrenotazione.ATTIVA)
                        && !p.verificaStato(StatoPrenotazione.PROVVISORIA))
                .sorted(Comparator.comparing(Prenotazione::getDataSessione).reversed())
                .toList();
        return PrenotazioneMapper.toDettaglioList(storico);
    }

    public DettaglioPrenotazioneBean recuperaDettaglioPrenotazione(String sessionId, String codiceUnivoco)
            throws SessioneNonValidaException, OperazioneNonConsentitaException {
        Studente studente = SessionHelper.requireStudente(sessionId);
        Prenotazione prenotazione = caricaPrenotazioneDiProprieta(studente, codiceUnivoco);
        return PrenotazioneMapper.toDettaglioBean(prenotazione);
    }

    public String cancellaPrenotazione(String sessionId, String codiceUnivoco)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, PagamentoException {
        return cancellaPrenotazione(sessionId, codiceUnivoco, LocalDateTime.now(ZoneId.systemDefault()));
    }

    public String cancellaPrenotazione(String sessionId, String codiceUnivoco, LocalDateTime istanteCorrente)
            throws SessioneNonValidaException, OperazioneNonConsentitaException, PagamentoException {
        Studente studente = SessionHelper.requireStudente(sessionId);
        Prenotazione prenotazione = caricaPrenotazioneDiProprieta(studente, codiceUnivoco);
        LocalDateTime riferimento = istanteCorrente != null
                ? istanteCorrente
                : LocalDateTime.now(ZoneId.systemDefault());

        if (!prenotazione.isAnnullabileEntroTermini(riferimento)) {
            throw new OperazioneNonConsentitaException(
                    "La prenotazione non e' annullabile: deve essere attiva e a piu' di 2 ore dall'inizio");
        }

        if (prenotazione.getImportoTotale() > 0.0) {
            PagamentoBean storno = new PagamentoBean(
                    prenotazione.getCodiceUnivoco(),
                    prenotazione.getImportoTotale(),
                    "STORNO_AUTOMATICO",
                    "REF-" + prenotazione.getCodiceUnivoco());
            boolean stornato = pagamentoBoundary.elaboraStorno(storno);
            if (!stornato) {
                throw new PagamentoException("Impossibile elaborare lo storno per la prenotazione " + codiceUnivoco);
            }
        }

        prenotazione.annulla();
        DAOFactory.getInstance().createPrenotazioneDAO()
                .updateStato(prenotazione.getCodiceUnivoco(), StatoPrenotazione.CANCELLATA);

        EventoPrenotazione evento = new EventoPrenotazione(
                prenotazione.getCodiceUnivoco(),
                prenotazione.getAulaStudio().getCodiceAula(),
                studente.getEmailContatto(),
                TipoEvento.PRENOTAZIONE_CANCELLATA,
                prenotazione.getImportoTotale(),
                riferimento);
        PrenotazioneEventManager.getInstance().pubblicaEvento(evento);

        return "Prenotazione " + prenotazione.getCodiceUnivoco() + " cancellata correttamente";
    }

    private static Prenotazione caricaPrenotazioneDiProprieta(Studente studente, String codiceUnivoco)
            throws OperazioneNonConsentitaException {
        PrenotazioneDAO prenotazioneDAO = DAOFactory.getInstance().createPrenotazioneDAO();
        Prenotazione prenotazione = prenotazioneDAO.findByCodice(codiceUnivoco);
        if (prenotazione == null || !prenotazione.appartieneA(studente)) {
            throw new OperazioneNonConsentitaException(
                    "Prenotazione non trovata o non appartenente allo studente autenticato");
        }
        return prenotazione;
    }
}
