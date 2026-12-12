package it.studyhub.config;

import it.studyhub.exception.ConfigException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

/**
 * Carica e fornisce la configurazione applicativa da {@code config.properties},
 * con fallback su {@code config.properties.example} e valori di default sicuri
 * (modalita' DEMO) per garantire l'esecuzione anche in ambienti CI senza file locale.
 */
public final class AppConfig {

    private static final String CONFIG_FILE = "config.properties";
    private static final String EXAMPLE_CONFIG_FILE = "config.properties.example";

    private static final String KEY_PERSISTENCE_TYPE = "persistence.type";
    private static final String KEY_VIEW_TYPE = "view.type";
    private static final String KEY_FS_DATA_DIR = "fs.data.dir";
    private static final String KEY_DB_URL = "db.url";
    private static final String KEY_DB_USER = "db.user";
    private static final String KEY_DB_PASSWORD = "db.password";

    private static final String DEFAULT_FS_DIR = "data";
    private static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/studyhub";
    private static final String DEFAULT_DB_USER = "root";
    private static final String DEFAULT_DB_PASSWORD = "";

    private final Properties properties;

    private static final class Holder {
        private static final AppConfig INSTANCE = new AppConfig();
    }

    private AppConfig() {
        this.properties = loadProperties();
    }

    public static AppConfig getInstance() {
        return Holder.INSTANCE;
    }

    private Properties loadProperties() {
        Properties loaded = new Properties();
        ClassLoader classLoader = AppConfig.class.getClassLoader();
        if (tryLoadResource(classLoader, CONFIG_FILE, loaded)) {
            return loaded;
        }
        tryLoadResource(classLoader, EXAMPLE_CONFIG_FILE, loaded);
        return loaded;
    }

    private boolean tryLoadResource(ClassLoader classLoader, String resourceName, Properties target) {
        try (InputStream is = classLoader.getResourceAsStream(resourceName)) {
            if (is == null) {
                return false;
            }
            target.load(is);
            return true;
        } catch (IOException e) {
            throw new ConfigException("Errore durante il caricamento della configurazione: " + resourceName, e);
        }
    }

    public PersistenceMode getPersistenceMode() {
        String raw = properties.getProperty(KEY_PERSISTENCE_TYPE, PersistenceMode.DEMO.name()).trim();
        try {
            return PersistenceMode.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ConfigException("Valore non valido per " + KEY_PERSISTENCE_TYPE + ": " + raw, e);
        }
    }

    public UiMode getUiMode() {
        String raw = properties.getProperty(KEY_VIEW_TYPE, UiMode.JAVAFX.name()).trim();
        try {
            return UiMode.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ConfigException("Valore non valido per " + KEY_VIEW_TYPE + ": " + raw, e);
        }
    }

    public String getFsDataDir() {
        return properties.getProperty(KEY_FS_DATA_DIR, DEFAULT_FS_DIR).trim();
    }

    public String getDbUrl() {
        return properties.getProperty(KEY_DB_URL, DEFAULT_DB_URL).trim();
    }

    public String getDbUser() {
        return properties.getProperty(KEY_DB_USER, DEFAULT_DB_USER).trim();
    }

    public String getDbPassword() {
        return properties.getProperty(KEY_DB_PASSWORD, DEFAULT_DB_PASSWORD);
    }

    public void setPersistenceMode(PersistenceMode mode) {
        Objects.requireNonNull(mode, "PersistenceMode non puo' essere null");
        properties.setProperty(KEY_PERSISTENCE_TYPE, mode.name());
    }

    public void setUiMode(UiMode mode) {
        Objects.requireNonNull(mode, "UiMode non puo' essere null");
        properties.setProperty(KEY_VIEW_TYPE, mode.name());
    }

    public void setFsDataDir(String fsDataDir) {
        Objects.requireNonNull(fsDataDir, "La directory dati FileSystem non puo' essere null");
        properties.setProperty(KEY_FS_DATA_DIR, fsDataDir.trim());
    }

    public void setDbConfig(String dbUrl, String dbUser, String dbPassword) {
        Objects.requireNonNull(dbUrl, "L'URL del database non puo' essere null");
        Objects.requireNonNull(dbUser, "L'utente del database non puo' essere null");
        properties.setProperty(KEY_DB_URL, dbUrl.trim());
        properties.setProperty(KEY_DB_USER, dbUser.trim());
        properties.setProperty(KEY_DB_PASSWORD, dbPassword != null ? dbPassword : "");
    }
}
