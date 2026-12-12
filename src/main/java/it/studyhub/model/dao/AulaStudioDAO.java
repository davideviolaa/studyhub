package it.studyhub.model.dao;

import it.studyhub.model.domain.AulaStudio;

import java.util.List;

/**
 * Interfaccia DAO per la persistenza delle aule studio e dei relativi aggregati
 * (postazioni, fasce orarie e servizi extra).
 */
public interface AulaStudioDAO {

    List<AulaStudio> findAllAttive();

    AulaStudio findByCodice(String codiceAula);

    List<AulaStudio> findByGestore(String codiceOperatore);

    void saveOrUpdate(AulaStudio aula);

    void associaGestore(String codiceOperatore, String codiceAula);
}
