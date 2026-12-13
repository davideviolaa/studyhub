package it.studyhub.boundary.view.javafx;

import it.studyhub.app.AppContext;
import it.studyhub.bean.ComunicazioneBean;
import it.studyhub.bean.DettaglioPrenotazioneBean;
import it.studyhub.bean.RecensioneBean;
import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.GestionePrenotazioniView;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.controller.GestisciPrenotazioniController;
import it.studyhub.controller.InserisciRecensioneController;
import it.studyhub.controller.InviaComunicazioniController;
import it.studyhub.exception.StudyHubException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;

/**
 * Implementazione JavaFX (FXML) di {@link GestionePrenotazioniView} per
 * consultazione, cancellazione, recensioni e comunicazioni Studente (VOPC 06-07).
 */
public class FXGestionePrenotazioniView extends AbstractFxView implements GestionePrenotazioniView {

    private static final String FXML_PATH = "/fxml/gestione_prenotazioni.fxml";

    private final GestisciPrenotazioniController gestisciController;
    private final InserisciRecensioneController recensioneController;
    private final InviaComunicazioniController comunicazioniController;

    private List<DettaglioPrenotazioneBean> attiveCorrenti = List.of();
    private List<DettaglioPrenotazioneBean> storicoCorrente = List.of();

    @FXML
    private Label userLabel;
    @FXML
    private ListView<String> attiveListView;
    @FXML
    private ListView<String> storicoListView;
    @FXML
    private ListView<String> comunicazioniListView;
    @FXML
    private ComboBox<Integer> votoCombo;
    @FXML
    private TextField commentoField;
    @FXML
    private Label dettaglioLabel;
    @FXML
    private Label statusLabel;

    public FXGestionePrenotazioniView(Stage stage) {
        super(stage);
        this.gestisciController = new GestisciPrenotazioniController(
                AppContext.getInstance().getPagamentoBoundary());
        this.recensioneController = new InserisciRecensioneController();
        this.comunicazioniController = new InviaComunicazioniController(
                AppContext.getInstance().getEmailBoundary());
    }

    @Override
    public void display() {
        FxSceneManager.loadScene(getStage(), FXML_PATH, this, "StudyHub - Le mie Prenotazioni");
    }

    @Override
    public void showError(String message) {
        registraMessaggio(message, statusLabel, STYLE_ERROR);
    }

    @Override
    public void mostraElencoPrenotazioni(List<DettaglioPrenotazioneBean> attive,
                                         List<DettaglioPrenotazioneBean> storico) {
        this.attiveCorrenti = attive != null ? List.copyOf(attive) : List.of();
        this.storicoCorrente = storico != null ? List.copyOf(storico) : List.of();
        popolaListView(attiveListView, formattaElenco(attiveCorrenti));
        popolaListView(storicoListView, formattaElenco(storicoCorrente));
    }

    @Override
    public void mostraDettaglioECodice(DettaglioPrenotazioneBean dettaglio) {
        String testo = "Codice: " + dettaglio.getCodiceUnivoco()
                + " | " + dettaglio.getNomeAula() + " (Posto " + dettaglio.getCodicePostazione() + ")"
                + " | " + dettaglio.getDataSessione() + " " + dettaglio.getFasciaOraria()
                + " | EUR " + String.format(Locale.ROOT, "%.2f", dettaglio.getImportoTotale());
        registraMessaggio(testo, dettaglioLabel, STYLE_OK);
    }

    @Override
    public void mostraEsitoCancellazione(boolean esito, String messaggio) {
        registraMessaggio(messaggio, statusLabel, esito ? STYLE_OK : STYLE_ERROR);
    }

    public void caricaElenco() {
        String sid = requireSessionId();
        if (sid == null) {
            return;
        }
        try {
            mostraElencoPrenotazioni(
                    gestisciController.recuperaPrenotazioniAttive(sid),
                    gestisciController.recuperaStoricoPrenotazioni(sid));
            List<String> avvisi = comunicazioniController.recuperaComunicazioni(sid).stream()
                    .map(FXGestionePrenotazioniView::formattaComunicazione)
                    .toList();
            popolaListView(comunicazioniListView, avvisi);
        } catch (StudyHubException e) {
            showError(e.getMessage());
        }
    }

    public DettaglioPrenotazioneBean caricaDettaglio(String codiceUnivoco) {
        String sid = requireSessionId();
        if (sid == null) {
            return null;
        }
        try {
            DettaglioPrenotazioneBean det = gestisciController.recuperaDettaglioPrenotazione(sid, codiceUnivoco);
            mostraDettaglioECodice(det);
            return det;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return null;
        }
    }

    public boolean cancella(String codiceUnivoco) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            String msg = gestisciController.cancellaPrenotazione(sid, codiceUnivoco);
            mostraEsitoCancellazione(true, msg);
            caricaElenco();
            return true;
        } catch (StudyHubException e) {
            mostraEsitoCancellazione(false, e.getMessage());
            return false;
        }
    }

    public boolean pubblicaRecensione(String codicePrenotazione, int voto, String commento) {
        String sid = requireSessionId();
        if (sid == null) {
            return false;
        }
        try {
            recensioneController.pubblicaRecensione(sid, new RecensioneBean(codicePrenotazione, voto, commento));
            if (commentoField != null) {
                commentoField.clear();
            }
            registraMessaggio("Recensione pubblicata con successo!", statusLabel, STYLE_OK);
            return true;
        } catch (StudyHubException e) {
            showError(e.getMessage());
            return false;
        }
    }

    public List<DettaglioPrenotazioneBean> getAttiveCorrenti() {
        return attiveCorrenti;
    }

    public List<DettaglioPrenotazioneBean> getStoricoCorrente() {
        return storicoCorrente;
    }

    static List<String> formattaElenco(List<DettaglioPrenotazioneBean> lista) {
        return lista.stream()
                .map(d -> d.getCodiceUnivoco() + " | " + d.getNomeAula()
                        + " | " + d.getDataSessione() + " " + d.getFasciaOraria() + " | " + d.getStato())
                .toList();
    }

    static String formattaComunicazione(ComunicazioneBean c) {
        return "[" + c.tipologiaAvviso() + "] " + c.oggetto() + ": " + c.testoMessaggio();
    }

    @FXML
    private void initialize() {
        SessioneBean sessione = AppContext.getInstance().getSessioneCorrente();
        if (sessione != null) {
            userLabel.setText(sessione.email() + " (Studente)");
        }
        votoCombo.getItems().setAll(5, 4, 3, 2, 1);
        votoCombo.getSelectionModel().selectFirst();
        caricaElenco();
    }

    @FXML
    private void onDettaglioClick() {
        String codice = getCodiceSelezionato(attiveListView, attiveCorrenti);
        if (codice != null) {
            caricaDettaglio(codice);
        }
    }

    @FXML
    private void onCancellaClick() {
        String codice = getCodiceSelezionato(attiveListView, attiveCorrenti);
        if (codice != null) {
            cancella(codice);
        }
    }

    @FXML
    private void onPubblicaRecensioneClick() {
        String codice = getCodiceSelezionato(storicoListView, storicoCorrente);
        if (codice != null) {
            Integer voto = votoCombo.getValue();
            pubblicaRecensione(codice, voto != null ? voto : 5, commentoField.getText());
        }
    }

    @FXML
    private void onTornaAdAule() {
        ViewFactory.getInstance().createPrenotazioneView().display();
    }

    @FXML
    private void onLogoutClick() {
        eseguiLogout();
    }

    private String getCodiceSelezionato(ListView<String> view, List<DettaglioPrenotazioneBean> sorgente) {
        int idx = view.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= sorgente.size()) {
            showError("Seleziona prima una prenotazione dall'elenco.");
            return null;
        }
        return sorgente.get(idx).getCodiceUnivoco();
    }
}
