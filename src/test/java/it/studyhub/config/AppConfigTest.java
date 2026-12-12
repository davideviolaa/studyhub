package it.studyhub.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test di unita' per il caricamento e la gestione della configurazione applicativa.
 *
 * @author Davide Viola
 */
class AppConfigTest {

    @AfterEach
    void restoreDefaults() {
        AppConfig config = AppConfig.getInstance();
        config.setPersistenceMode(PersistenceMode.DEMO);
        config.setUiMode(UiMode.JAVAFX);
    }

    @Test
    void singletonRestituisceConfigurazioneValidaConDefault() {
        AppConfig config = AppConfig.getInstance();
        assertSame(config, AppConfig.getInstance());
        assertNotNull(config.getPersistenceMode());
        assertNotNull(config.getUiMode());
        assertFalse(config.getFsDataDir().isBlank());
        assertFalse(config.getDbUrl().isBlank());
        assertFalse(config.getDbUser().isBlank());
        assertNotNull(config.getDbPassword());
    }

    @Test
    void permetteCambioModalitaPersistenzaEInterfaccia() {
        AppConfig config = AppConfig.getInstance();

        config.setPersistenceMode(PersistenceMode.FILESYSTEM);
        assertEquals(PersistenceMode.FILESYSTEM, config.getPersistenceMode());

        config.setPersistenceMode(PersistenceMode.JDBC);
        assertEquals(PersistenceMode.JDBC, config.getPersistenceMode());

        config.setUiMode(UiMode.CLI);
        assertEquals(UiMode.CLI, config.getUiMode());
    }

    @Test
    void rifiutaValoriNullSuSetterConfigurazione() {
        AppConfig config = AppConfig.getInstance();
        assertThrows(NullPointerException.class, () -> config.setPersistenceMode(null));
        assertThrows(NullPointerException.class, () -> config.setUiMode(null));
    }
}
