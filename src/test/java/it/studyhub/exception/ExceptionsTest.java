package it.studyhub.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Test di unita' sulla gerarchia di eccezioni checked (dominio) e unchecked (infrastruttura)
 * e sulla corretta propagazione del messaggio e della causa (exception chaining).
 *
 * @author Davide Viola
 */
class ExceptionsTest {

    private static final String MSG = "Errore di test";

    @Test
    void eccezioniDiDominioEstendonoStudyHubExceptionEMantengonoCausa() {
        Throwable cause = new IllegalStateException("causa radice");

        StudyHubException base = new StudyHubException(MSG);
        StudyHubException baseCause = new StudyHubException(MSG, cause);
        assertEquals(MSG, base.getMessage());
        assertSame(cause, baseCause.getCause());

        assertCheckedException(new AutenticazioneException(MSG), new AutenticazioneException(MSG, cause), cause);
        assertCheckedException(new SessioneNonValidaException(MSG), new SessioneNonValidaException(MSG, cause), cause);
        assertCheckedException(new ValidazioneException(MSG), new ValidazioneException(MSG, cause), cause);
        assertCheckedException(new PostazioneNonDisponibileException(MSG), new PostazioneNonDisponibileException(MSG, cause), cause);
        assertCheckedException(new CodiceScontoNonValidoException(MSG), new CodiceScontoNonValidoException(MSG, cause), cause);
        assertCheckedException(new PagamentoException(MSG), new PagamentoException(MSG, cause), cause);
        assertCheckedException(new OperazioneNonConsentitaException(MSG), new OperazioneNonConsentitaException(MSG, cause), cause);
    }

    @Test
    void eccezioniInfrastrutturaliSonoUncheckedEMantengonoCausa() {
        Throwable cause = new RuntimeException("errore I/O");

        assertUncheckedException(new DAOException(MSG), new DAOException(MSG, cause), cause);
        assertUncheckedException(new ConfigException(MSG), new ConfigException(MSG, cause), cause);
        assertUncheckedException(new ViewException(MSG), new ViewException(MSG, cause), cause);
    }

    private void assertCheckedException(StudyHubException simple, StudyHubException wrapped, Throwable cause) {
        assertInstanceOf(StudyHubException.class, simple);
        assertEquals(MSG, simple.getMessage());
        assertEquals(MSG, wrapped.getMessage());
        assertSame(cause, wrapped.getCause());
    }

    private void assertUncheckedException(RuntimeException simple, RuntimeException wrapped, Throwable cause) {
        assertInstanceOf(RuntimeException.class, simple);
        assertEquals(MSG, simple.getMessage());
        assertEquals(MSG, wrapped.getMessage());
        assertSame(cause, wrapped.getCause());
    }
}
