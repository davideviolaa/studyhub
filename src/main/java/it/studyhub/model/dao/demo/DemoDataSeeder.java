package it.studyhub.model.dao.demo;

import it.studyhub.model.dao.AulaStudioDAO;
import it.studyhub.model.dao.CodiceScontoDAO;
import it.studyhub.model.dao.UtenteDAO;
import it.studyhub.model.domain.AulaStudio;
import it.studyhub.model.domain.CodiceSconto;
import it.studyhub.model.domain.FasciaOraria;
import it.studyhub.model.domain.Gestore;
import it.studyhub.model.domain.Postazione;
import it.studyhub.model.domain.ServizioExtra;
import it.studyhub.model.domain.Studente;
import it.studyhub.model.domain.enumerations.TipoSconto;
import it.studyhub.model.domain.enumerations.TipoTariffaServizio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Popola i DAO in-memory della modalita' DEMO con dati iniziali realistici
 * coerenti con i casi d'uso e i prototipi UI di StudyHub.
 */
public final class DemoDataSeeder {

    private static final String ZONA_SILENZIOSA = "Zona Silenziosa";
    private static final String DOTAZIONE_STANDARD = "Presa elettrica e lampada LED";

    private DemoDataSeeder() {
        // Classe utility
    }

    public static void seed(UtenteDAO utenteDAO, AulaStudioDAO aulaDAO, CodiceScontoDAO codiceScontoDAO) {
        Studente mario = new Studente("Mario", "Rossi", "mario.rossi@uniroma2.it", "Studente123!");
        Gestore laura = new Gestore("Laura", "Bianchi", "laura.bianchi@studyhub.it", "Gestore123!",
                "OP-01", "0672590001");

        AulaStudio aulaTv = creaAulaTorVergata();
        AulaStudio aulaCentro = creaAulaCentro();

        laura.registraAula(aulaTv);
        laura.registraAula(aulaCentro);

        utenteDAO.save(mario);
        utenteDAO.save(laura);

        aulaDAO.saveOrUpdate(aulaTv);
        aulaDAO.saveOrUpdate(aulaCentro);
        aulaDAO.associaGestore(laura.getCodiceOperatore(), aulaTv.getCodiceAula());
        aulaDAO.associaGestore(laura.getCodiceOperatore(), aulaCentro.getCodiceAula());

        codiceScontoDAO.save(new CodiceSconto("STUDY2", "BUONO", TipoSconto.IMPORTO_FISSO,
                2.00, LocalDate.of(2027, 12, 31), true));
        codiceScontoDAO.save(new CodiceSconto("TORV20", "CONVENZIONE", TipoSconto.PERCENTUALE,
                20.0, LocalDate.of(2027, 12, 31), true));
    }

    private static AulaStudio creaAulaTorVergata() {
        AulaStudio aula = new AulaStudio("AULA-TV1", "Aula Studio Tor Vergata",
                "Via del Politecnico 1, Roma", 30, 2.00,
                List.of("Wi-Fi Fibra", "Prese USB-C", "Climatizzazione"));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(18, 0), 1.0));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(18, 0), LocalTime.of(22, 0), 1.0));
        aula.aggiungiOAggiornaPostazione(new Postazione("A1", ZONA_SILENZIOSA, DOTAZIONE_STANDARD));
        aula.aggiungiOAggiornaPostazione(new Postazione("A2", ZONA_SILENZIOSA, DOTAZIONE_STANDARD));
        aula.aggiungiOAggiornaPostazione(new Postazione("B3", "Zona Finestra", "Presa USB-C e leggio"));
        aula.aggiungiOAggiornaServizioExtra(new ServizioExtra("EXT-MON", "Monitor esterno",
                "Monitor 24 pollici HDMI", 3.00, TipoTariffaServizio.FISSA));
        aula.aggiungiOAggiornaServizioExtra(new ServizioExtra("EXT-LCK", "Armadietto personale",
                "Armadietto con serratura", 1.50, TipoTariffaServizio.FISSA));
        aula.aggiungiOAggiornaServizioExtra(new ServizioExtra("EXT-TAB", "Noleggio tablet",
                "Tablet con penna digitale", 1.50, TipoTariffaServizio.ORARIA));
        return aula;
    }

    private static AulaStudio creaAulaCentro() {
        AulaStudio aula = new AulaStudio("AULA-CEN", "Spazio Studio Centro",
                "Via Cavour 42, Roma", 20, 2.50,
                List.of("Wi-Fi", "Area Relax", "Stampante"));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(9, 0), LocalTime.of(13, 0), 1.0));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(14, 0), LocalTime.of(18, 0), 1.0));
        aula.aggiungiOAggiornaFasciaOraria(new FasciaOraria(LocalTime.of(18, 0), LocalTime.of(22, 0), 1.0));
        aula.aggiungiOAggiornaPostazione(new Postazione("C1", ZONA_SILENZIOSA, DOTAZIONE_STANDARD));
        aula.aggiungiOAggiornaPostazione(new Postazione("C2", "Zona Gruppi", "Lavagna condivisa"));
        aula.aggiungiOAggiornaServizioExtra(new ServizioExtra("EXT-KIT", "Kit cancelleria",
                "Blocco note, penne ed evidenziatori", 2.00, TipoTariffaServizio.FISSA));
        return aula;
    }
}
