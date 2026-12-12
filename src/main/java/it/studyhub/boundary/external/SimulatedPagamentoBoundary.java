package it.studyhub.boundary.external;

import it.studyhub.bean.PagamentoBean;
import it.studyhub.exception.PagamentoException;
import it.studyhub.exception.ValidazioneException;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Implementazione simulata di {@link APIPagamentoBoundary} per l'esecuzione locale,
 * i test e la dimostrazione dei flussi di pagamento, rifiuto (est. 10a) e storno.
 */
public class SimulatedPagamentoBoundary implements APIPagamentoBoundary {

    private static final String METODO_RIFIUTATO = "RIFIUTATA";
    private static final String PREFISSO_TOKEN_FALLITO = "FAIL";

    private final AtomicBoolean forzaRifiuto = new AtomicBoolean(false);
    private final List<PagamentoBean> pagamentiElaborati = new CopyOnWriteArrayList<>();
    private final List<PagamentoBean> storniElaborati = new CopyOnWriteArrayList<>();

    @Override
    public boolean elaboraPagamento(PagamentoBean bean) throws PagamentoException {
        validaBean(bean);
        if (deveRifiutare(bean)) {
            throw new PagamentoException("Transazione rifiutata dal gateway di pagamento esterno");
        }
        pagamentiElaborati.add(bean);
        return true;
    }

    @Override
    public boolean elaboraStorno(PagamentoBean bean) throws PagamentoException {
        validaBean(bean);
        if (forzaRifiuto.get()) {
            throw new PagamentoException("Impossibile completare lo storno presso il gateway esterno");
        }
        storniElaborati.add(bean);
        return true;
    }

    public void setForzaRifiuto(boolean rifiuta) {
        this.forzaRifiuto.set(rifiuta);
    }

    public List<PagamentoBean> getPagamentiElaborati() {
        return Collections.unmodifiableList(pagamentiElaborati);
    }

    public List<PagamentoBean> getStorniElaborati() {
        return Collections.unmodifiableList(storniElaborati);
    }

    private static void validaBean(PagamentoBean bean) throws PagamentoException {
        if (bean == null) {
            throw new PagamentoException("I dati di pagamento sono obbligatori");
        }
        try {
            bean.validaSintassi();
        } catch (ValidazioneException e) {
            throw new PagamentoException("Dati di pagamento non validi: " + e.getMessage(), e);
        }
    }

    private boolean deveRifiutare(PagamentoBean bean) {
        if (forzaRifiuto.get()) {
            return true;
        }
        if (bean.metodoPagamento() != null
                && METODO_RIFIUTATO.equalsIgnoreCase(bean.metodoPagamento().trim())) {
            return true;
        }
        return bean.tokenTransazione() != null
                && bean.tokenTransazione().trim().toUpperCase(Locale.ROOT).startsWith(PREFISSO_TOKEN_FALLITO);
    }
}
