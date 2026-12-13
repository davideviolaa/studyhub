package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.PrenotazioneDAO;
import it.studyhub.model.domain.Prenotazione;
import it.studyhub.model.domain.enumerations.StatoPrenotazione;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementazione In-Memory (Demo) di PrenotazioneDAO.
 */
public class DemoPrenotazioneDAO implements PrenotazioneDAO {

    private final ConcurrentMap<String, Prenotazione> store = new ConcurrentHashMap<>();

    @Override
    public Prenotazione findByCodice(String codiceUnivoco) {
        if (codiceUnivoco == null || codiceUnivoco.isBlank()) {
            return null;
        }
        return store.get(codiceUnivoco.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public List<Prenotazione> findByStudente(String emailStudente) {
        if (emailStudente == null || emailStudente.isBlank()) {
            return List.of();
        }
        String target = emailStudente.trim();
        return store.values().stream()
                .filter(p -> p.getStudente().haEmail(target))
                .toList();
    }

    @Override
    public List<Prenotazione> findByAula(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return List.of();
        }
        String target = codiceAula.trim().toUpperCase(Locale.ROOT);
        return store.values().stream()
                .filter(p -> p.getAulaStudio().getCodiceAula().equalsIgnoreCase(target))
                .toList();
    }

    @Override
    public void save(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione da salvare non puo' essere null");
        String key = prenotazione.getCodiceUnivoco() != null
                ? prenotazione.getCodiceUnivoco().toUpperCase(Locale.ROOT)
                : prenotazione.getIdBozza().toUpperCase(Locale.ROOT);
        store.put(key, prenotazione);
        prenotazione.getAulaStudio().registraPrenotazione(prenotazione);
    }

    @Override
    public void updateStato(String codiceUnivoco, StatoPrenotazione nuovoStato) {
        Objects.requireNonNull(nuovoStato, "Il nuovo stato non puo' essere null");
        Prenotazione esistente = findByCodice(codiceUnivoco);
        if (esistente == null) {
            return;
        }
        Prenotazione aggiornata = Prenotazione.builder(
                        esistente.getStudente(),
                        esistente.getAulaStudio(),
                        esistente.getPostazione(),
                        esistente.getDataSessione(),
                        esistente.getFasciaOraria())
                .idBozza(esistente.getIdBozza())
                .codiceUnivoco(esistente.getCodiceUnivoco())
                .serviziExtra(esistente.getServiziExtra())
                .codiceSconto(esistente.getCodiceSconto())
                .importoTotale(esistente.getImportoTotale())
                .stato(nuovoStato)
                .timestampCreazione(esistente.getTimestampCreazione())
                .build();
        store.put(codiceUnivoco.trim().toUpperCase(Locale.ROOT), aggiornata);
        aggiornata.getAulaStudio().registraPrenotazione(aggiornata);
    }
}
