package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.domain.AulaStudio;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementazione In-Memory (Demo) di AulaStudioDAO.
 */
public class DemoAulaStudioDAO implements AulaStudioDAO {

    private final ConcurrentMap<String, AulaStudio> store = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Set<String>> aulePerGestore = new ConcurrentHashMap<>();

    @Override
    public List<AulaStudio> findAllAttive() {
        return store.values().stream()
                .filter(AulaStudio::isAttiva)
                .toList();
    }

    @Override
    public AulaStudio findByCodice(String codiceAula) {
        if (codiceAula == null || codiceAula.isBlank()) {
            return null;
        }
        return store.get(codiceAula.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public List<AulaStudio> findByGestore(String codiceOperatore) {
        if (codiceOperatore == null || codiceOperatore.isBlank()) {
            return List.of();
        }
        Set<String> codici = aulePerGestore.getOrDefault(
                codiceOperatore.trim().toUpperCase(Locale.ROOT), Collections.emptySet());
        return codici.stream()
                .map(store::get)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public void saveOrUpdate(AulaStudio aula) {
        Objects.requireNonNull(aula, "L'aula studio da salvare non puo' essere null");
        store.put(aula.getCodiceAula().toUpperCase(Locale.ROOT), aula);
    }

    @Override
    public void associaGestore(String codiceOperatore, String codiceAula) {
        Objects.requireNonNull(codiceOperatore, "Il codice operatore non puo' essere null");
        Objects.requireNonNull(codiceAula, "Il codice aula non puo' essere null");
        aulePerGestore
                .computeIfAbsent(codiceOperatore.trim().toUpperCase(Locale.ROOT), k -> ConcurrentHashMap.newKeySet())
                .add(codiceAula.trim().toUpperCase(Locale.ROOT));
    }
}
