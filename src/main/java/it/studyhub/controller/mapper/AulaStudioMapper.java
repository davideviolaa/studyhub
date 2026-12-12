package it.studyhub.controller.mapper;

import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.ServizioExtra;

import java.util.List;
import java.util.Objects;

/**
 * Converte le Entity relative alle aule studio nei rispettivi Bean (separazione BCE).
 */
public final class AulaStudioMapper {

    private AulaStudioMapper() {
        // Classe utility
    }

    public static AulaStudioBean toBean(AulaStudio aula) {
        Objects.requireNonNull(aula, "L'aula studio da mappare non puo' essere null");
        AulaStudioBean bean = new AulaStudioBean();
        bean.setCodiceAula(aula.getCodiceAula());
        bean.setNome(aula.getNome());
        bean.setIndirizzo(aula.getIndirizzo());
        bean.setCapienzaMassima(aula.getCapienzaMassima());
        bean.setTariffaOraria(aula.getTariffaOraria());
        bean.setServiziInclusi(aula.getServiziInclusi());
        bean.setFasceOrarie(aula.getFasceOrarie().stream()
                .map(AulaStudioMapper::toFasciaBean)
                .toList());
        bean.setAttiva(aula.isAttiva());
        return bean;
    }

    public static List<AulaStudioBean> toBeanList(List<AulaStudio> aule) {
        if (aule == null) {
            return List.of();
        }
        return aule.stream().map(AulaStudioMapper::toBean).toList();
    }

    public static FasciaOrariaBean toFasciaBean(FasciaOraria fascia) {
        Objects.requireNonNull(fascia, "La fascia oraria da mappare non puo' essere null");
        return new FasciaOrariaBean(fascia.getOraInizio(), fascia.getOraFine(), fascia.getCoefficienteTariffa());
    }

    public static PostazioneBean toPostazioneBean(Postazione postazione) {
        Objects.requireNonNull(postazione, "La postazione da mappare non puo' essere null");
        return new PostazioneBean(
                postazione.getCodicePostazione(),
                postazione.getZona(),
                postazione.getDotazioneBase(),
                postazione.getStato().name());
    }

    public static ServizioExtraBean toServizioExtraBean(ServizioExtra servizio) {
        Objects.requireNonNull(servizio, "Il servizio extra da mappare non puo' essere null");
        return new ServizioExtraBean(
                servizio.getCodiceServizio(),
                servizio.getNome(),
                servizio.getDescrizione(),
                servizio.getCostoUnitario(),
                servizio.getTipoTariffa().name(),
                servizio.isDisponibile());
    }
}
