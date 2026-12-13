package it.studyhub.controller.mapper;

import it.studyhub.bean.CodiceScontoBean;
import it.studyhub.model.domain.CodiceSconto;

import java.util.Objects;

public final class CodiceScontoMapper {

    private CodiceScontoMapper() {
        // Classe utility
    }

    public static CodiceScontoBean toBean(CodiceSconto codiceSconto, double valoreApplicato, boolean valido) {
        Objects.requireNonNull(codiceSconto, "Il codice sconto da mappare non puo' essere null");
        return new CodiceScontoBean(
                codiceSconto.getCodice(),
                codiceSconto.getTipoSconto().name(),
                valoreApplicato,
                valido);
    }
}
