package it.studyhub.model.dao;

import it.studyhub.model.domain.AulaStudio;

import java.util.List;

public interface AulaStudioDAO {

    List<AulaStudio> findAllAttive();

    AulaStudio findByCodice(String codiceAula);

    List<AulaStudio> findByGestore(String codiceOperatore);

    void saveOrUpdate(AulaStudio aula);

    void associaGestore(String codiceOperatore, String codiceAula);
}
