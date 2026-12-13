package it.studyhub.model.dao;

import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;

import java.util.List;

/**
 * Interfaccia DAO per la persistenza delle prenotazioni.
 */
public interface PrenotazioneDAO {

    Prenotazione findByCodice(String codiceUnivoco);

    List<Prenotazione> findByStudente(String emailStudente);

    List<Prenotazione> findByAula(String codiceAula);

    void save(Prenotazione prenotazione);

    void updateStato(String codiceUnivoco, StatoPrenotazione nuovoStato);
}
