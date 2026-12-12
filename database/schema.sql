-- StudyHub - Schema relazionale MySQL 8/9 (compatibile anche con H2 MODE=MySQL)

CREATE TABLE IF NOT EXISTS utenti (
    email VARCHAR(120) PRIMARY KEY,
    ruolo VARCHAR(20) NOT NULL,
    nome VARCHAR(80) NOT NULL,
    cognome VARCHAR(80) NOT NULL,
    password VARCHAR(255) NOT NULL,
    attivo BOOLEAN NOT NULL DEFAULT TRUE,
    codice_identificativo VARCHAR(64) NOT NULL,
    dettaglio VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS aule_studio (
    codice_aula VARCHAR(32) PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    indirizzo VARCHAR(200) NOT NULL,
    capienza_massima INT NOT NULL,
    tariffa_oraria DECIMAL(10, 2) NOT NULL,
    servizi_inclusi TEXT,
    attiva BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS gestore_aule (
    codice_operatore VARCHAR(64) NOT NULL,
    codice_aula VARCHAR(32) NOT NULL,
    PRIMARY KEY (codice_operatore, codice_aula),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS postazioni (
    codice_aula VARCHAR(32) NOT NULL,
    codice_postazione VARCHAR(32) NOT NULL,
    zona VARCHAR(80) NOT NULL,
    dotazione_base VARCHAR(200) NOT NULL,
    stato VARCHAR(30) NOT NULL,
    PRIMARY KEY (codice_aula, codice_postazione),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS fasce_orarie (
    codice_aula VARCHAR(32) NOT NULL,
    ora_inizio TIME NOT NULL,
    ora_fine TIME NOT NULL,
    coefficiente_tariffa DECIMAL(6, 2) NOT NULL DEFAULT 1.00,
    PRIMARY KEY (codice_aula, ora_inizio, ora_fine),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS servizi_extra (
    codice_aula VARCHAR(32) NOT NULL,
    codice_servizio VARCHAR(32) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    descrizione VARCHAR(255) NOT NULL,
    costo_unitario DECIMAL(10, 2) NOT NULL,
    tipo_tariffa VARCHAR(20) NOT NULL,
    disponibile BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (codice_aula, codice_servizio),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS codici_sconto (
    codice VARCHAR(32) PRIMARY KEY,
    tipologia VARCHAR(40) NOT NULL,
    tipo_sconto VARCHAR(20) NOT NULL,
    valore_sconto DECIMAL(10, 2) NOT NULL,
    universita_convenzionata VARCHAR(120),
    data_scadenza DATE NOT NULL,
    utilizzabile BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS prenotazioni (
    id_bozza VARCHAR(64) PRIMARY KEY,
    codice_univoco VARCHAR(32) UNIQUE,
    email_studente VARCHAR(120) NOT NULL,
    codice_aula VARCHAR(32) NOT NULL,
    codice_postazione VARCHAR(32) NOT NULL,
    data_sessione DATE NOT NULL,
    ora_inizio TIME NOT NULL,
    ora_fine TIME NOT NULL,
    codice_sconto VARCHAR(32),
    importo_totale DECIMAL(10, 2) NOT NULL,
    stato VARCHAR(20) NOT NULL,
    timestamp_creazione TIMESTAMP NOT NULL,
    FOREIGN KEY (email_studente) REFERENCES utenti(email),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula),
    FOREIGN KEY (codice_aula, codice_postazione) REFERENCES postazioni(codice_aula, codice_postazione),
    FOREIGN KEY (codice_sconto) REFERENCES codici_sconto(codice)
);

CREATE TABLE IF NOT EXISTS prenotazione_servizi_extra (
    id_bozza VARCHAR(64) NOT NULL,
    codice_aula VARCHAR(32) NOT NULL,
    codice_servizio VARCHAR(32) NOT NULL,
    PRIMARY KEY (id_bozza, codice_aula, codice_servizio),
    FOREIGN KEY (id_bozza) REFERENCES prenotazioni(id_bozza) ON DELETE CASCADE,
    FOREIGN KEY (codice_aula, codice_servizio) REFERENCES servizi_extra(codice_aula, codice_servizio)
);

CREATE TABLE IF NOT EXISTS recensioni (
    codice_prenotazione VARCHAR(32) PRIMARY KEY,
    codice_aula VARCHAR(32) NOT NULL,
    punteggio INT NOT NULL,
    commento TEXT,
    data_pubblicazione DATE NOT NULL,
    FOREIGN KEY (codice_prenotazione) REFERENCES prenotazioni(codice_univoco) ON DELETE CASCADE,
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS comunicazioni (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email_mittente VARCHAR(120) NOT NULL,
    codice_aula VARCHAR(32),
    tipologia_avviso VARCHAR(40) NOT NULL,
    oggetto VARCHAR(160) NOT NULL,
    testo_messaggio TEXT NOT NULL,
    data_invio TIMESTAMP NOT NULL,
    FOREIGN KEY (email_mittente) REFERENCES utenti(email),
    FOREIGN KEY (codice_aula) REFERENCES aule_studio(codice_aula) ON DELETE SET NULL
);
