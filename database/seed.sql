-- StudyHub - Dati iniziali dimostrativi allineati a DemoDataSeeder

INSERT INTO utenti (email, ruolo, nome, cognome, password, attivo, codice_identificativo, dettaglio)
VALUES
    ('mario.rossi@uniroma2.it', 'STUDENTE', 'Mario', 'Rossi', 'Studente123!', TRUE, '', ''),
    ('laura.bianchi@studyhub.it', 'GESTORE', 'Laura', 'Bianchi', 'Gestore123!', TRUE, 'OP-01', '0672590001');

INSERT INTO aule_studio (codice_aula, nome, indirizzo, capienza_massima, tariffa_oraria, servizi_inclusi, attiva)
VALUES
    ('AULA-TV1', 'Aula Studio Tor Vergata', 'Via del Politecnico 1, Roma', 30, 2.00, 'Wi-Fi Fibra|Prese USB-C|Climatizzazione', TRUE),
    ('AULA-CEN', 'Spazio Studio Centro', 'Via Cavour 42, Roma', 20, 2.50, 'Wi-Fi|Area Relax|Stampante', TRUE);

INSERT INTO gestore_aule (codice_operatore, codice_aula)
VALUES
    ('OP-01', 'AULA-TV1'),
    ('OP-01', 'AULA-CEN');

INSERT INTO postazioni (codice_aula, codice_postazione, zona, dotazione_base, stato)
VALUES
    ('AULA-TV1', 'A1', 'Zona Silenziosa', 'Presa elettrica e lampada LED', 'DISPONIBILE'),
    ('AULA-TV1', 'A2', 'Zona Silenziosa', 'Presa elettrica e lampada LED', 'DISPONIBILE'),
    ('AULA-TV1', 'B3', 'Zona Finestra', 'Presa USB-C e leggio', 'DISPONIBILE'),
    ('AULA-CEN', 'C1', 'Zona Silenziosa', 'Presa elettrica e lampada LED', 'DISPONIBILE'),
    ('AULA-CEN', 'C2', 'Zona Gruppi', 'Lavagna condivisa', 'DISPONIBILE');

INSERT INTO fasce_orarie (codice_aula, ora_inizio, ora_fine, coefficiente_tariffa)
VALUES
    ('AULA-TV1', '09:00:00', '13:00:00', 1.00),
    ('AULA-TV1', '14:00:00', '18:00:00', 1.00),
    ('AULA-TV1', '18:00:00', '22:00:00', 1.00),
    ('AULA-CEN', '09:00:00', '13:00:00', 1.00),
    ('AULA-CEN', '14:00:00', '18:00:00', 1.00),
    ('AULA-CEN', '18:00:00', '22:00:00', 1.00);

INSERT INTO servizi_extra (codice_aula, codice_servizio, nome, descrizione, costo_unitario, tipo_tariffa, disponibile)
VALUES
    ('AULA-TV1', 'EXT-MON', 'Monitor esterno', 'Monitor 24 pollici HDMI', 3.00, 'FISSA', TRUE),
    ('AULA-TV1', 'EXT-LCK', 'Armadietto personale', 'Armadietto con serratura', 1.50, 'FISSA', TRUE),
    ('AULA-TV1', 'EXT-TAB', 'Noleggio tablet', 'Tablet con penna digitale', 1.50, 'ORARIA', TRUE),
    ('AULA-CEN', 'EXT-KIT', 'Kit cancelleria', 'Blocco note, penne ed evidenziatori', 2.00, 'FISSA', TRUE);

INSERT INTO codici_sconto (codice, tipologia, tipo_sconto, valore_sconto, data_scadenza, utilizzabile)
VALUES
    ('STUDY2', 'BUONO', 'IMPORTO_FISSO', 2.00, '2027-12-31', TRUE),
    ('TORV20', 'CONVENZIONE', 'PERCENTUALE', 20.00, '2027-12-31', TRUE);
