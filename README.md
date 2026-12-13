# StudyHub

Applicazione desktop per la ricerca, prenotazione, personalizzazione e gestione di postazioni in aule studio universitarie, realizzata per il corso di **Ingegneria del Software e Progettazione Web (ISPW)** — Università degli Studi di Roma "Tor Vergata".

**Autore:** Davide Viola

---

## Funzionalità Principali (11 Casi d'Uso)

### Area Studente
1. **Registrati** (`RegistrazioneController`): creazione account studente con controllo unicità email e matricola.
2. **Login / Logout** (`LoginController`): autenticazione multi-ruolo con gestione sessione isolata per utente.
3. **Prenota Postazione** (`PrenotaPostazioneController`): consultazione aule attive, verifica disponibilità per data/fascia, creazione bozza provvisoria, pagamento tramite gateway esterno simulato e generazione codice univoco di check-in (`SH-...`).
4. **Richiedi Servizi Extra** (`RichiediServiziExtraController`): aggiunta dinamica di dotazioni extra a tariffa fissa o oraria con ricalcolo immediato del totale.
5. **Applica Codice Sconto** (`ApplicaCodiceScontoController`): validazione e applicazione di buoni o convenzioni universitarie (importo fisso o percentuale).
6. **Gestisci Prenotazioni** (`GestisciPrenotazioniController`): consultazione prenotazioni attive e storico, visualizzazione codice check-in e cancellazione con storno automatico (fino a 2 ore prima dell'inizio).
7. **Inserisci Recensione** (`InserisciRecensioneController`): pubblicazione valutazioni (1–5) e commenti su sessioni completate.

### Area Gestore
8. **Gestisci Aule Studio** (`GestisciAuleController`): creazione, modifica e disattivazione aule, configurazione postazioni, fasce orarie e servizi extra.
9. **Invia Comunicazioni Globali** (`InviaComunicazioniController`): pubblicazione e invio email di avvisi operativi per singola sede o globali (con coda di recupero in caso di servizio offline).
10. **Monitora Prenotazioni** (`MonitoraPrenotazioniController`): elenco cronologico per sede e notifiche attive in tempo reale tramite pattern Observer.
11. **Valida Check-In** (`ValidaCheckInController`): verifica del codice univoco e transizione della prenotazione a `COMPLETATA`.

---

## Architettura e Design Pattern

Il progetto adotta una rigorosa architettura **BCE (Boundary – Control – Entity)** con separazione totale tra layer di presentazione (Bean), logica applicativa stateless (Controller), modello di dominio OO (Entity) e persistenza (DAO).

Design Pattern GoF implementati:
- **Abstract Factory + Singleton (DAO)** — `DAOFactory` (`DemoDAOFactory`, `FileSystemDAOFactory`, `JdbcDAOFactory`) per tutti i 6 DAO (`Utente`, `AulaStudio`, `Prenotazione`, `CodiceSconto`, `Recensione`, `Comunicazione`).
- **Abstract Factory + Singleton (View)** — `ViewFactory` (`JavaFXViewFactory`, `CliViewFactory`) per supportare in modo intercambiabile GUI JavaFX (FXML + CSS) e CLI.
- **Singleton** — `DBConnectionManager` (connessione JDBC centralizzata) e `SessionManager` (registro thread-safe di istanze `Sessione` non-Singleton per supporto multi-utente).
- **Decorator** — `PrenotazioneComponent`, `PrenotazioneBase`, `ServizioExtraFissoDecorator`, `ServizioExtraOrarioDecorator`, `CodiceScontoDecorator` per il calcolo dinamico dell'importo.
- **Observer (Pull Model Thread-Safe)** — `PrenotazioneEventManager` (`<<Singleton>>`), `EmailNotificaObserver` (con coda di accodamento per estensione `11a`) e `GestoreMonitorObserver`.

---

## Requisiti e Avvio

- **Java:** JDK 25
- **Build:** Maven 3.9+
- **Database (opzionale, solo per modalità `JDBC`):** MySQL 8/9

### Configurazione
Copiare `src/main/resources/config.properties.example` in `src/main/resources/config.properties` (oppure usare gli argomenti da riga di comando per fare override):

```properties
persistence.type=DEMO      # DEMO | FILESYSTEM | JDBC
view.type=JAVAFX           # JAVAFX | CLI
fs.data.dir=data
db.url=jdbc:mysql://localhost:3306/studyhub
db.user=root
db.password=LA_TUA_PASSWORD
```

### Modalità di esecuzione
- **JavaFX + DEMO** *(in-memory, nessuna scrittura su disco)*:
  ```bash
  mvn javafx:run
  ```
  oppure avviando `it.studyhub.app.Main` da IntelliJ IDEA.
- **Override tramite argomenti (`Program arguments`)**:
  - `--mode=DEMO --ui=CLI`
  - `--mode=FILESYSTEM --ui=JAVAFX` *(al primo avvio popola automaticamente i CSV in `data/` se vuota)*
  - `--mode=FILESYSTEM --ui=CLI`
  - `--mode=JDBC --ui=JAVAFX` *(dopo aver eseguito `database/schema.sql` e `database/seed.sql` su MySQL)*

### Credenziali Demo Precaricate
| Ruolo | Email | Password | Note |
|---|---|---|---|
| **Studente** | `mario.rossi@uniroma2.it` | `Studente123!` | Codici sconto: `STUDY2` (-2,00 €), `TORV20` (-20% Tor Vergata) |
| **Gestore** | `laura.bianchi@studyhub.it` | `Gestore123!` | Gestisce `AULA-TV1` e `AULA-CEN` |

*(Per simulare un rifiuto del gateway pagamenti in fase di prenotazione, selezionare metodo `RIFIUTATA` oppure inserire un token che inizi con `FAIL`).*

---

## Test, Coverage e Analisi Statica

```bash
mvn clean verify
```

- **JUnit 5:** 16 suite, 73 test di unità e integrazione (inclusi test JDBC su H2 in `MODE=MySQL` su `database/schema.sql` e `database/seed.sql`, test FileSystem CSV su `@TempDir`, test CLI end-to-end e test viste JavaFX).
- **JaCoCo & SonarCloud:** analisi automatizzata via GitHub Actions (`.github/workflows/build.yml`) con Quality Gate attivo (0 issues, copertura combinata > 85%).
