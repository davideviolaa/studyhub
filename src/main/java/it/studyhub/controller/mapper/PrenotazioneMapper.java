package it.studyhub.controller.mapper;

import it.studyhub.bean.CheckInBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.ServizioExtra;

import java.util.List;
import java.util.Objects;

/**
 * Converte l'Entity Prenotazione nei relativi Bean di scambio verso la View.
 */
public final class PrenotazioneMapper {

    private static final String MSG_PRENOTAZIONE_NULL = "La prenotazione da mappare non puo' essere null";

    private PrenotazioneMapper() {
        // Classe utility
    }

    public static PrenotazioneBean toBean(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, MSG_PRENOTAZIONE_NULL);
        PrenotazioneBean bean = new PrenotazioneBean();
        bean.setIdBozza(prenotazione.getIdBozza());
        bean.setCodiceAula(prenotazione.getAulaStudio().getCodiceAula());
        bean.setDataSessione(prenotazione.getDataSessione());
        bean.setOraInizio(prenotazione.getFasciaOraria().getOraInizio());
        bean.setOraFine(prenotazione.getFasciaOraria().getOraFine());
        bean.setCodicePostazione(prenotazione.getPostazione().getCodicePostazione());
        bean.setCodiceUnivoco(prenotazione.getCodiceUnivoco());
        bean.setServiziExtraSelezionati(prenotazione.getServiziExtra().stream()
                .map(ServizioExtra::getCodiceServizio)
                .toList());
        bean.setCodiceScontoApplicato(prenotazione.getCodiceSconto() != null
                ? prenotazione.getCodiceSconto().getCodice()
                : null);
        bean.setImportoTotale(prenotazione.getImportoTotale());
        return bean;
    }

    public static DettaglioPrenotazioneBean toDettaglioBean(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, MSG_PRENOTAZIONE_NULL);
        DettaglioPrenotazioneBean bean = new DettaglioPrenotazioneBean();
        bean.setCodiceUnivoco(prenotazione.getCodiceUnivoco());
        bean.setNomeAula(prenotazione.getAulaStudio().getNome());
        bean.setIndirizzoAula(prenotazione.getAulaStudio().getIndirizzo());
        bean.setCodicePostazione(prenotazione.getPostazione().getCodicePostazione());
        bean.setDataSessione(prenotazione.getDataSessione());
        bean.setFasciaOraria(prenotazione.getFasciaOraria().formattaIntervallo());
        bean.setNominativoStudente(prenotazione.getStudente().getNominativo());
        bean.setStato(prenotazione.getStato().name());
        bean.setImportoTotale(prenotazione.getImportoTotale());
        return bean;
    }

    public static List<DettaglioPrenotazioneBean> toDettaglioList(List<Prenotazione> prenotazioni) {
        if (prenotazioni == null) {
            return List.of();
        }
        return prenotazioni.stream().map(PrenotazioneMapper::toDettaglioBean).toList();
    }

    public static CheckInBean toCheckInBean(Prenotazione prenotazione, boolean accessoValidato) {
        Objects.requireNonNull(prenotazione, MSG_PRENOTAZIONE_NULL);
        return new CheckInBean(
                prenotazione.getCodiceUnivoco(),
                prenotazione.getStudente().getNominativo(),
                prenotazione.getPostazione().getCodicePostazione(),
                prenotazione.getFasciaOraria().formattaIntervallo(),
                prenotazione.getStato().name(),
                accessoValidato);
    }
}
