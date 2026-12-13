package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.AulaStudioBean;
import it.studyhub.bean.PagamentoBean;
import it.studyhub.bean.PrenotazioneBean;
import it.studyhub.bean.ServizioExtraBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.PrenotazioneView;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.controller.ApplicaCodiceScontoController;
import it.studyhub.controller.PrenotaPostazioneController;
import it.studyhub.controller.RichiediServiziExtraController;
import it.studyhub.exception.StudyHubException;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Implementazione JavaFX (FXML) di {@link PrenotazioneView} per il flusso
 * completo Prenota Postazione, Servizi Extra e Codice Sconto (VOPC 03-05).
 */
public class FXPrenotazioneView extends AbstractFxView implements PrenotazioneView {

    private static final String FXML_PATH = "/fxml/prenotazione.fxml";
    private static final String FORMATO_EURO = "%.2f";

    private final PrenotaPostazioneController prenotaController;
    private final RichiediServiziExtraController serviziController;
    private final ApplicaCodiceScontoController scontoController;

    private List<AulaStudioBean> auleCaricate = List.of();
    private PrenotazioneBean bozzaCorrente;

    @FXML
    private Label userLabel;
    @FXML
    private ListView<String> auleListView;
    @FXML
    private DatePicker dataPicker;
    @FXML
    private ComboBox<String> fasciaCombo;
    @FXML
    private VBox extraCheckBoxContainer;
    @FXML
    private TextField scontoField;
    @FXML
    private ComboBox<String> metodoPagamentoCombo;
    @FXML
    private TextField tokenField;
    @FXML
    private Label riepilogoLabel;
    @FXML
    private Label codiceConfermaLabel;
    @FXML
    private Label statusLabel;

    public FXPrenotazioneView(Stage stage) {
        super(stage);
        this.prenotaController = new PrenotaPostazioneController(
                AppContext.getInstance().getPagamentoBoundary());
        this.serviziController = new RichiediServiziExtraController();
        this.scontoController = new ApplicaCodiceScontoController();
    }

    @Override
    public void display() {
        FxSceneManager.loadScene(getStage(), FXML_PATH, this, "StudyHub - Prenota Postazione");
    }

    @Override
    public void showError(String message) {
        registraMessaggio(message, statusLabel, STYLE_ERROR);
    }

    @Override
    public void mostraAuleDisponibili(List<AulaStudioBean> aule) {
        this.auleCaricate = aule != null ? List.copyOf(aule) : List.of();
        List<String> righe = auleCaricate.stream()
                .map(FXPrenotazioneView::formattaRigaAula)
                .toList();
        popolaListView(auleListView, righe);
        if (auleListView != null && !auleCaricate.isEmpty()) {
            auleListView.getSelectionModel().selectFirst();
            aggiornaFasceEDotazioniAula(auleCaricate.getFirst());
        }
    }

    @Override
    public void mostraRiepilogoProvvisorio(PrenotazioneBean prenotazione) {
        this.bozzaCorrente = prenotazione;
        String testo = formattaRiepilogo(prenotazione);
        if (riepilogoLabel != null) {
            riepilogoLabel.setText(testo);
            codiceConfermaLabel.setVisible(false);
        }
        registraMessaggio("Riepilogo aggiornato (" + prenotazione.getIdBozza() + ")", statusLabel, STYLE_OK);
    }

    @Override
    public void mostraConfermaPrenotazione(PrenotazioneBean prenotazione) {
        this.bozzaCorrente = prenotazione;
        if (codiceConfermaLabel != null) {
            codiceConfermaLabel.setText(prenotazione.getCodiceUnivoco());
            codiceConfermaLabel.setVisible(true);
        }
        registraMessaggio("Prenotazione confermata! Codice: " + prenotazione.getCodiceUnivoco(), statusLabel, STYLE_OK);
    }

    @Override
    public void comunicaAvvisoEmailAccodata(String messaggio) {
        registraMessaggio(messaggio, statusLabel, STYLE_WARN);
    }

    @Override
    public void comunicaErroreOIndisponibilita(String motivo) {
        showError(motivo);
    }

    public List<AulaStudioBean> caricaAule() {
        String sid = requireSessionId();
        if (sid == null) {
            return List.of();
        }
        try {
            List<AulaStudioBean> aule = prenotaController.recuperaAuleDisponibili(sid);
            mostraAuleDisponibili(aule);
            return aule;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return List.of();
        }
    }

    public PrenotazioneBean preparaRiepilogo(String codiceAula, LocalDate data,
                                             LocalTime oraInizio, LocalTime oraFine) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        PrenotazioneBean req = new PrenotazioneBean();
        req.setCodiceAula(codiceAula);
        req.setDataSessione(data);
        req.setOraInizio(oraInizio);
        req.setOraFine(oraFine);
        try {
            PrenotazioneBean bozza = prenotaController.verificaDisponibilitaEPreparaRiepilogo(sid, req);
            mostraRiepilogoProvvisorio(bozza);
            return bozza;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return null;
        }
    }

    public PrenotazioneBean applicaServiziExtra(List<String> codiciServizi) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        try {
            PrenotazioneBean aggiornata = serviziController.aggiungiServiziAPrenotazione(sid, codiciServizi);
            mostraRiepilogoProvvisorio(aggiornata);
            return aggiornata;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return null;
        }
    }

    public PrenotazioneBean applicaCodiceSconto(String codice) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        try {
            PrenotazioneBean aggiornata = scontoController.validaEApplicaCodice(sid, codice);
            mostraRiepilogoProvvisorio(aggiornata);
            return aggiornata;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return null;
        }
    }

    public PrenotazioneBean confermaPagamento(String metodo, String token) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        PagamentoBean pag = (bozzaCorrente != null && bozzaCorrente.getImportoTotale() > 0.0)
                ? new PagamentoBean(bozzaCorrente.getIdBozza(), bozzaCorrente.getImportoTotale(), metodo, token)
                : null;
        try {
            PrenotazioneBean confermata = prenotaController.finalizzaPrenotazione(sid, pag);
            mostraConfermaPrenotazione(confermata);
            if (AppContext.getInstance().getEmailObserver().isUltimaNotificaAccodata()) {
                comunicaAvvisoEmailAccodata("Prenotazione confermata, email di riepilogo accodata.");
            }
            return confermata;
        } catch (StudyHubException e) {
            comunicaErroreOIndisponibilita(e.getMessage());
            return null;
        }
    }

    public void annullaProcedura() {
        String sid = requireSessionId();
        if (sid == null) {
            return;
        }
        try {
            prenotaController.annullaProcedura(sid);
            this.bozzaCorrente = null;
            registraMessaggio("Procedura annullata.", statusLabel, STYLE_OK);
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    public PrenotazioneBean getBozzaCorrente() {
        return bozzaCorrente;
    }

    static String formattaRigaAula(AulaStudioBean aula) {
        return aula.getCodiceAula() + " - " + aula.getNome()
                + " (EUR " + String.format(Locale.ROOT, FORMATO_EURO, aula.getTariffaOraria()) + "/h)";
    }

    static String formattaRiepilogo(PrenotazioneBean p) {
        String sconto = p.getCodiceScontoApplicato() != null
                ? "\nSconto: " + p.getCodiceScontoApplicato() : "";
        return "Aula: " + p.getCodiceAula()
                + "\nPostazione: " + p.getCodicePostazione()
                + "\nData: " + p.getDataSessione()
                + "\nFascia: " + p.getOraInizio() + " - " + p.getOraFine()
                + "\nServizi extra: " + p.getServiziExtraSelezionati()
                + sconto
                + "\n\nTotale: EUR " + String.format(Locale.ROOT, FORMATO_EURO, p.getImportoTotale());
    }

    @FXML
    private void initialize() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione != null) {
            userLabel.setText(sessione.email() + " (Studente)");
        }
        dataPicker.setValue(LocalDate.now(ZoneId.systemDefault()).plusDays(1));
        popolaComboBox(metodoPagamentoCombo, List.of("CARTA", "PAYPAL", "RIFIUTATA"));
        auleListView.getSelectionModel().selectedIndexProperty().addListener((_, _, newV) -> {
            int idx = newV.intValue();
            if (idx >= 0 && idx < auleCaricate.size()) {
                aggiornaFasceEDotazioniAula(auleCaricate.get(idx));
            }
        });
        caricaAule();
    }

    @FXML
    private void onPreparaRiepilogoClick() {
        int idx = auleListView.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= auleCaricate.size() || fasciaCombo.getValue() == null) {
            showError("Seleziona un'aula e una fascia oraria.");
            return;
        }
        String[] orari = fasciaCombo.getValue().split(" - ");
        preparaRiepilogo(auleCaricate.get(idx).getCodiceAula(), dataPicker.getValue(),
                LocalTime.parse(orari[0]), LocalTime.parse(orari[1]));
    }

    @FXML
    private void onApplicaExtraClick() {
        List<String> selezionati = new ArrayList<>();
        extraCheckBoxContainer.getChildren().forEach(node -> {
            if (node instanceof CheckBox cb && cb.isSelected() && cb.getUserData() instanceof String codice) {
                selezionati.add(codice);
            }
        });
        applicaServiziExtra(selezionati);
    }

    @FXML
    private void onApplicaScontoClick() {
        applicaCodiceSconto(scontoField.getText());
    }

    @FXML
    private void onConfermaPagamentoClick() {
        String token = tokenField.getText().isBlank() ? "TX-FX" : tokenField.getText();
        confermaPagamento(metodoPagamentoCombo.getValue(), token);
    }

    @FXML
    private void onAnnullaClick() {
        annullaProcedura();
    }

    @FXML
    private void onVaiAPrenotazioni() {
        ViewFactory.getInstance().createGestionePrenotazioniView().display();
    }

    @FXML
    private void onLogoutClick() {
        eseguiLogout();
    }

    private void aggiornaFasceEDotazioniAula(AulaStudioBean aula) {
        List<String> fasce = aula.getFasceOrarie().stream()
                .map(f -> f.oraInizio() + " - " + f.oraFine())
                .toList();
        popolaComboBox(fasciaCombo, fasce);
        extraCheckBoxContainer.getChildren().clear();
        String sid = requireSessionId();
        if (sid == null) {
            return;
        }
        try {
            for (ServizioExtraBean s : serviziController.recuperaServiziDisponibili(sid, aula.getCodiceAula())) {
                CheckBox cb = new CheckBox(s.nome() + " (+EUR "
                        + String.format(Locale.ROOT, FORMATO_EURO, s.costoUnitario()) + " " + s.tipoTariffa() + ")");
                cb.setUserData(s.codiceServizio());
                extraCheckBoxContainer.getChildren().add(cb);
            }
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }
}
