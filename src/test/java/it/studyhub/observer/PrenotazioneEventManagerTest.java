package it.studyhub.observer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Test di unita' per il Design Pattern GoF Observer (modello Pull thread-safe).
 *
 * @author Davide Viola
 */
class PrenotazioneEventManagerTest {

    @AfterEach
    void tearDown() {
        PrenotazioneEventManager.getInstance().reset();
    }

    @Test
    void singletonNotificaMultipliObserverInModelloPullEGestisceDetach() {
        PrenotazioneEventManager manager = PrenotazioneEventManager.getInstance();
        assertSame(manager, PrenotazioneEventManager.getInstance());

        List<EventoPrenotazione> ricevutiGestore = new ArrayList<>();
        List<EventoPrenotazione> ricevutiEmail = new ArrayList<>();

        Observer observerGestore = () -> ricevutiGestore.add(manager.getState());
        Observer observerEmail = () -> ricevutiEmail.add(manager.getState());

        manager.attach(observerGestore);
        manager.attach(observerEmail);

        EventoPrenotazione eventoCreazione = new EventoPrenotazione(
                "SH-ABCD1234", "AULA-TV1", "mario@uniroma2.it",
                TipoEvento.PRENOTAZIONE_CREATA, 9.00, LocalDateTime.now(ZoneId.systemDefault()));
        manager.pubblicaEvento(eventoCreazione);

        assertEquals(1, ricevutiGestore.size());
        assertEquals(1, ricevutiEmail.size());
        assertEquals(TipoEvento.PRENOTAZIONE_CREATA, ricevutiGestore.get(0).tipoEvento());
        assertEquals("SH-ABCD1234", ricevutiEmail.get(0).codicePrenotazione());

        manager.detach(observerEmail);

        EventoPrenotazione eventoCheckIn = new EventoPrenotazione(
                "SH-ABCD1234", "AULA-TV1", "mario@uniroma2.it",
                TipoEvento.CHECKIN_VALIDATO, 9.00, LocalDateTime.now(ZoneId.systemDefault()));
        manager.pubblicaEvento(eventoCheckIn);

        assertEquals(2, ricevutiGestore.size());
        assertEquals(1, ricevutiEmail.size());
        assertEquals(TipoEvento.CHECKIN_VALIDATO, ricevutiGestore.get(1).tipoEvento());
    }
}
