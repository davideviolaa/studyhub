package it.studyhub.boundary.external;

import it.studyhub.bean.PagamentoBean;
import it.studyhub.exception.PagamentoException;

public interface APIPagamentoBoundary {

    boolean elaboraPagamento(PagamentoBean bean) throws PagamentoException;

    boolean elaboraStorno(PagamentoBean bean) throws PagamentoException;
}
