package it.studyhub.session;

import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Studente;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test di unita' per il Singleton SessionManager e la gestione multi-utente di Sessione.
 *
 * @author Davide Viola
 */
class SessionManagerTest {

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().chiudiTutteLeSessioni();
    }

    @Test
    void singletonRestituisceSempreLaStessaIstanza() {
        SessionManager first = SessionManager.getInstance();
        SessionManager second = SessionManager.getInstance();
        assertSame(first, second);
    }

    @Test
    void sessioniMultiUtenteSonoDistinteEIndipendenti() {
        SessionManager manager = SessionManager.getInstance();
        Studente studente = new Studente("Luca", "Neri", "luca@uniroma2.it", "Pass1!", "0300001", "Tor Vergata");
        Gestore gestore = new Gestore("Anna", "Blu", "anna@studyhub.it", "Pass2!", "OP-99", "0699999");

        Sessione sessioneStudente = manager.creaNuovaSessione(studente);
        Sessione sessioneGestore = manager.creaNuovaSessione(gestore);

        assertNotEquals(sessioneStudente.getSessionId(), sessioneGestore.getSessionId());
        assertTrue(manager.sessioneValida(sessioneStudente.getSessionId()));
        assertTrue(manager.sessioneValida(sessioneGestore.getSessionId()));
        assertEquals(studente, manager.getSessione(sessioneStudente.getSessionId()).getUtente());
        assertEquals(gestore, manager.getSessione(sessioneGestore.getSessionId()).getUtente());

        // Chiudere una sessione non invalida l'altra
        manager.chiudiSessione(sessioneStudente.getSessionId());
        assertFalse(manager.sessioneValida(sessioneStudente.getSessionId()));
        assertNull(manager.getSessione(sessioneStudente.getSessionId()));
        assertTrue(manager.sessioneValida(sessioneGestore.getSessionId()));
        assertNotNull(sessioneGestore.getDataCreazione());

        // SessionId nullo, vuoto o inesistente
        assertNull(manager.getSessione(null));
        assertNull(manager.getSessione(" "));
        assertFalse(manager.sessioneValida("inesistente"));
        manager.chiudiSessione(null);
        manager.chiudiSessione("inesistente");

        // Disattivazione utente rende la sessione non valida
        gestore.setAttivo(false);
        assertFalse(manager.sessioneValida(sessioneGestore.getSessionId()));
    }
}
