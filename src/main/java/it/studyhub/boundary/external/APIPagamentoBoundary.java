package it.studyhub.boundary.external;

import it.studyhub.bean.PagamentoBean;
import it.studyhub.exception.PagamentoException;

/**
 * Boundary verso il sistema esterno API Pagamento per l'addebito e lo storno
 * degli importi delle prenotazioni (VOPC 03 e VOPC 06).
 */
public interface APIPagamentoBoundary {

    boolean elaboraPagamento(PagamentoBean bean) throws PagamentoException;

    boolean elaboraStorno(PagamentoBean bean) throws PagamentoException;
}
