package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.CheckInBean;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.FasciaOrariaBean;
import it.studyhub.bean.PostazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.GestioneAuleView;
import it.studyhub.controller.GestisciAuleController;
import it.studyhub.controller.InviaComunicazioniController;
import it.studyhub.controller.MonitoraPrenotazioniController;
import it.studyhub.controller.ValidaCheckInController;
import it.studyhub.exception.StudyHubException;
import it.studyhub.observer.EventoPrenotazione;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/**
 * Implementazione JavaFX (FXML) di {@link GestioneAuleView} per tutte le
 * funzionalita' dell'area Gestore: Aule, Monitoraggio, Check-In e Comunicazioni (VOPC 08-11).
 */
public class FXGestioneAuleView extends AbstractFxView implements GestioneAuleView {

    private static final String FXML_PATH = "/fxml/gestione_aule.fxml";

    private final GestisciAuleController auleController;
    private final MonitoraPrenotazioniController monitoraController;
    private final ValidaCheckInController checkInController;
    private final InviaComunicazioniController comunicazioniController;

    private List<AulaStudioBean> auleGestite = List.of();

    @FXML
    private Label userLabel;
    @FXML
    private ListView<String> auleListView;
    @FXML
    private TextField codiceAulaField;
    @FXML
    private TextField nomeAulaField;
    @FXML
    private TextField indirizzoAulaField;
    @FXML
    private TextField capienzaField;
    @FXML
    private TextField tariffaField;
    @FXML
    private TextField postazioneCodiceField;
    @FXML
    private TextField postazioneZonaField;
    @FXML
    private TextField fasciaInizioField;
    @FXML
    private TextField fasciaFineField;
    @FXML
    private TextField extraCodiceField;
    @FXML
    private TextField extraNomeField;
    @FXML
    private TextField extraCostoField;
    @FXML
    private ComboBox<String> extraTipoCombo;
    @FXML
    private ComboBox<String> aulaMonitorCombo;
    @FXML
    private ListView<String> prenotazioniMonitorListView;
    @FXML
    private ListView<String> observerFeedListView;
    @FXML
    private TextField checkInCodiceField;
    @FXML
    private Label checkInEsitoLabel;
    @FXML
    private TextField comAulaField;
    @FXML
    private ComboBox<String> comTipoCombo;
    @FXML
    private TextField comOggettoField;
    @FXML
    private TextArea comTestoArea;
    @FXML
    private Label statusLabel;

    public FXGestioneAuleView(Stage stage) {
        super(stage);
        this.auleController = new GestisciAuleController();
        this.monitoraController = new MonitoraPrenotazioniController();
        this.checkInController = new ValidaCheckInController();
        this.comunicazioniController = new InviaComunicazioniController(
                AppContext.getInstance().getEmailBoundary());
    }

    @Override
    public void display() {
        FxSceneManager.loadScene(getStage(), FXML_PATH, this, "StudyHub - Area Gestore");
    }

    @Override
    public void showError(String message) {
        mostraEsitoOperazione(false, message);
    }

    @Override
    public void mostraAuleGestite(List<AulaStudioBean> aule) {
        this.auleGestite = aule != null ? List.copyOf(aule) : List.of();
        popolaListView(auleListView, auleGestite.stream().map(FXGestioneAuleView::formattaRigaAula).toList());
        popolaComboBox(aulaMonitorCombo, auleGestite.stream().map(AulaStudioBean::getCodiceAula).toList());
    }

    @Override
    public void mostraEsitoOperazione(boolean esito, String messaggio) {
        registraMessaggio(messaggio, statusLabel, esito ? STYLE_OK : STYLE_ERROR);
    }

    public List<AulaStudioBean> caricaAuleGestite() {
        String sid = requireSessionId();
        if (sid == null) {
            return List.of();
        }
        try {
            List<AulaStudioBean> aule = auleController.recuperaAuleGestite(sid);
            mostraAuleGestite(aule);
            popolaListView(observerFeedListView, formattaEventiObserver());
            return aule;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return List.of();
        }
    }

    public boolean creaAula(AulaStudioBean bean) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            AulaStudioBean creata = auleController.creaAulaStudio(sid, bean);
            mostraEsitoOperazione(true, "Aula creata: " + creata.getCodiceAula());
            caricaAuleGestite();
            return true;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return false;
        }
    }

    public boolean aggiungiPostazione(String codiceAula, PostazioneBean bean) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            auleController.aggiungiOAggiornaPostazione(sid, codiceAula, bean);
            mostraEsitoOperazione(true, "Postazione configurata in " + codiceAula);
            return true;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return false;
        }
    }

    public boolean aggiungiFascia(String codiceAula, FasciaOrariaBean bean) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            auleController.aggiungiOAggiornaFasciaOraria(sid, codiceAula, bean);
            mostraEsitoOperazione(true, "Fascia oraria configurata in " + codiceAula);
            return true;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return false;
        }
    }

    public boolean aggiungiExtra(String codiceAula, ServizioExtraBean bean) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            auleController.aggiungiOAggiornaServizioExtra(sid, codiceAula, bean);
            mostraEsitoOperazione(true, "Servizio extra configurato in " + codiceAula);
            return true;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return false;
        }
    }

    public boolean disattivaAula(String codiceAula) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            auleController.disattivaAulaStudio(sid, codiceAula);
            mostraEsitoOperazione(true, "Aula disattivata: " + codiceAula);
            caricaAuleGestite();
            return true;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return false;
        }
    }

    public List<DettaglioPrenotazioneBean> caricaMonitoraggio(String codiceAula) {
        String sid = requireSessionId();
        if (sid == null) {
            return List.of();
        }
        try {
            List<DettaglioPrenotazioneBean> lista = monitoraController.recuperaPrenotazioniPerSede(sid, codiceAula);
            List<String> righe = lista.stream().map(FXGestioneAuleView::formattaPrenotazioneMonitor).toList();
            popolaListView(prenotazioniMonitorListView, righe);
            popolaListView(observerFeedListView, formattaEventiObserver());
            return lista;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return List.of();
        }
    }

    public CheckInBean eseguiCheckIn(String codiceUnivoco) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        try {
            CheckInBean esito = checkInController.verificaEValidaCheckIn(sid, codiceUnivoco);
            String msg = "Accesso validato: " + esito.nominativoStudente()
                    + " (Postazione " + esito.codicePostazione() + ")";
            mostraEsitoOperazione(true, msg);
            registraMessaggio(msg, checkInEsitoLabel, STYLE_OK);
            if (checkInCodiceField != null) {
                checkInCodiceField.clear();
            }
            popolaListView(observerFeedListView, formattaEventiObserver());
            if (aulaMonitorCombo != null && aulaMonitorCombo.getValue() != null) {
                caricaMonitoraggio(aulaMonitorCombo.getValue());
            }
            return esito;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            registraMessaggio(e.getMessage(), checkInEsitoLabel, STYLE_ERROR);
            return null;
        }
    }

    public int inviaComunicazione(ComunicazioneBean bean) {
        String sid = requireSessionId();
        if (sid == null) {
            return 0;
        }
        try {
            int count = comunicazioniController.pubblicaEInviaComunicazione(sid, bean);
            mostraEsitoOperazione(true, "Comunicazione inviata a " + count + " studenti.");
            return count;
        } catch (StudyHubException e) {
            mostraEsitoOperazione(false, e.getMessage());
            return 0;
        }
    }

    static String formattaRigaAula(AulaStudioBean a) {
        return a.getCodiceAula() + " | " + a.getNome()
                + " | EUR " + String.format(Locale.ROOT, "%.2f", a.getTariffaOraria()) + "/h"
                + " | Attiva: " + a.isAttiva();
    }

    static String formattaPrenotazioneMonitor(DettaglioPrenotazioneBean d) {
        return d.getCodiceUnivoco() + " | " + d.getNominativoStudente()
                + " | Posto " + d.getCodicePostazione()
                + " | " + d.getDataSessione() + " " + d.getFasciaOraria() + " | " + d.getStato();
    }

    static List<String> formattaEventiObserver() {
        List<EventoPrenotazione> eventi = AppContext.getInstance().getGestoreMonitorObserver().getEventiRicevuti();
        return eventi.stream()
                .map(e -> "[" + e.tipoEvento() + "] " + e.codicePrenotazione()
                        + " | Aula " + e.codiceAula() + " | " + e.emailStudente())
                .toList();
    }

    @FXML
    private void initialize() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione != null) {
            userLabel.setText(sessione.email() + " (Gestore)");
        }
        popolaComboBox(extraTipoCombo, List.of("FISSA", "ORARIA"));
        popolaComboBox(comTipoCombo, List.of("AVVISO", "INFO", "URGENZA"));
        caricaAuleGestite();
        if (aulaMonitorCombo.getValue() != null) {
            caricaMonitoraggio(aulaMonitorCombo.getValue());
        }
    }

    @FXML
    private void onRefreshClick() {
        caricaAuleGestite();
    }

    @FXML
    private void onCreaAulaClick() {
        AulaStudioBean bean = new AulaStudioBean();
        bean.setCodiceAula(codiceAulaField.getText());
        bean.setNome(nomeAulaField.getText());
        bean.setIndirizzo(indirizzoAulaField.getText());
        bean.setCapienzaMassima(parseIntSafe(capienzaField.getText(), 0));
        bean.setTariffaOraria(parseDoubleSafe(tariffaField.getText(), -1.0));
        creaAula(bean);
    }

    @FXML
    private void onAggiungiPostazioneClick() {
        String aula = getCodiceAulaSelezionata();
        if (aula != null) {
            aggiungiPostazione(aula, new PostazioneBean(
                    postazioneCodiceField.getText(), postazioneZonaField.getText(), "Standard", "DISPONIBILE"));
        }
    }

    @FXML
    private void onAggiungiFasciaClick() {
        String aula = getCodiceAulaSelezionata();
        if (aula == null) {
            return;
        }
        try {
            aggiungiFascia(aula, new FasciaOrariaBean(
                    LocalTime.parse(fasciaInizioField.getText().trim()),
                    LocalTime.parse(fasciaFineField.getText().trim()), 1.0));
        } catch (DateTimeParseException _) {
            showError("Orari non validi (usare HH:mm).");
        }
    }

    @FXML
    private void onAggiungiExtraClick() {
        String aula = getCodiceAulaSelezionata();
        if (aula != null) {
            aggiungiExtra(aula, new ServizioExtraBean(
                    extraCodiceField.getText(), extraNomeField.getText(), "",
                    parseDoubleSafe(extraCostoField.getText(), -1.0), extraTipoCombo.getValue(), true));
        }
    }

    @FXML
    private void onDisattivaAulaClick() {
        String aula = getCodiceAulaSelezionata();
        if (aula != null) {
            disattivaAula(aula);
        }
    }

    @FXML
    private void onCaricaMonitoraggioClick() {
        if (aulaMonitorCombo.getValue() != null) {
            caricaMonitoraggio(aulaMonitorCombo.getValue());
        }
    }

    @FXML
    private void onValidaCheckInClick() {
        eseguiCheckIn(checkInCodiceField.getText());
    }

    @FXML
    private void onInviaComunicazioneClick() {
        String aula = comAulaField.getText().isBlank() ? null : comAulaField.getText().trim();
        inviaComunicazione(new ComunicazioneBean(
                aula, comOggettoField.getText(), comTestoArea.getText(), comTipoCombo.getValue()));
    }

    @FXML
    private void onLogoutClick() {
        eseguiLogout();
    }

    private String getCodiceAulaSelezionata() {
        int idx = auleListView.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= auleGestite.size()) {
            showError("Seleziona prima un'aula dall'elenco.");
            return null;
        }
        return auleGestite.get(idx).getCodiceAula();
    }
}
