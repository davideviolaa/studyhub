package it.studyhub.app;

import it.studyhub.bean.SessioneBean;
import it.studyhub.boundary.view.cli.CliGestioneAuleView;
import it.studyhub.boundary.view.cli.CliGestionePrenotazioniView;
import it.studyhub.boundary.view.cli.CliLoginView;
import it.studyhub.boundary.view.cli.CliPrenotazioneView;
import it.studyhub.boundary.view.factory.CliViewFactory;
import it.studyhub.boundary.view.factory.JavaFXViewFactory;
import it.studyhub.boundary.view.factory.ViewFactory;
import it.studyhub.boundary.view.javafx.FXGestioneAuleView;
import it.studyhub.boundary.view.javafx.FXGestionePrenotazioniView;
import it.studyhub.boundary.view.javafx.FXLoginView;
import it.studyhub.boundary.view.javafx.FXPrenotazioneView;
import it.studyhub.boundary.view.javafx.FxSceneManager;
import it.studyhub.config.AppConfig;
import it.studyhub.config.PersistenceMode;
import it.studyhub.config.UiMode;
import it.studyhub.model.dao.factory.DAOFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Test di unita' per AppContext, argomenti CLI di Main e Abstract Factory ViewFactory (DP2).
 *
 * @author Davide Viola
 */
class AppContextAndViewFactoryTest {

    @AfterEach
    void tearDown() {
        AppContext.getInstance().shutdown();
        CliViewFactory.setSharedIo(null);
        JavaFXViewFactory.setPrimaryStage(null);
        AppConfig.getInstance().setPersistenceMode(PersistenceMode.DEMO);
        AppConfig.getInstance().setUiMode(UiMode.JAVAFX);
    }

    @Test
    void viewFactoryRestituisceSingletonCliEJavaFxConTutteLeViste() {
        ViewFactory.reset();
        AppConfig.getInstance().setUiMode(UiMode.CLI);
        ViewFactory cliFactory = ViewFactory.getInstance();
        assertInstanceOf(CliViewFactory.class, cliFactory);
        assertSame(cliFactory, ViewFactory.getInstance());
        assertInstanceOf(CliLoginView.class, cliFactory.createLoginView());
        assertInstanceOf(CliPrenotazioneView.class, cliFactory.createPrenotazioneView());
        assertInstanceOf(CliGestionePrenotazioniView.class, cliFactory.createGestionePrenotazioniView());
        assertInstanceOf(CliGestioneAuleView.class, cliFactory.createGestioneAuleView());

        ViewFactory.init(UiMode.JAVAFX);
        ViewFactory fxFactory = ViewFactory.getInstance();
        assertInstanceOf(JavaFXViewFactory.class, fxFactory);
        assertInstanceOf(FXLoginView.class, fxFactory.createLoginView());
        assertInstanceOf(FXPrenotazioneView.class, fxFactory.createPrenotazioneView());
        assertInstanceOf(FXGestionePrenotazioniView.class, fxFactory.createGestionePrenotazioniView());
        assertInstanceOf(FXGestioneAuleView.class, fxFactory.createGestioneAuleView());
    }

    @Test
    void appContextEMainConfiguranoModalitaESessioneCorrente() {
        Main.applyCommandLineOverrides(null);
        Main.applyCommandLineOverrides(new String[]{null, "--mode=DEMO", "--ui=CLI", "--ignored"});
        assertEquals(PersistenceMode.DEMO, AppConfig.getInstance().getPersistenceMode());
        assertEquals(UiMode.CLI, AppConfig.getInstance().getUiMode());

        AppContext ctx = AppContext.getInstance();
        ctx.initializeFromConfig();
        assertNotNull(ctx.getPagamentoBoundary());
        assertNotNull(ctx.getEmailBoundary());
        assertNotNull(ctx.getEmailObserver());
        assertNotNull(ctx.getGestoreMonitorObserver());

        SessioneBean sessione = new SessioneBean("SID-1", "mario.rossi@uniroma2.it", "STUDENTE", true);
        ctx.setSessioneCorrente(sessione);
        assertEquals(sessione, ctx.getSessioneCorrente());
        ctx.pulisciSessioneCorrente();
        assertNull(ctx.getSessioneCorrente());

        assertDoesNotThrow(() -> FxSceneManager.loadScene(null, "/fxml/login.fxml", new Object(), "Test"));
    }

    @Test
    void seedFileSystemIfEmptyPopolaUnaSolaVoltaSoloInModalitaFileSystem(@TempDir Path tempDir) {
        AppContext ctx = AppContext.getInstance();
        ctx.initialize(PersistenceMode.DEMO, UiMode.CLI);
        ctx.seedFileSystemIfEmpty();

        AppConfig.getInstance().setFsDataDir(tempDir.toString());
        ctx.initialize(PersistenceMode.FILESYSTEM, UiMode.CLI);
        ctx.seedFileSystemIfEmpty();

        DAOFactory factory = DAOFactory.getInstance();
        assertEquals(2, factory.createAulaStudioDAO().findAllAttive().size());
        assertNotNull(factory.createUtenteDAO().findByEmail("laura.bianchi@studyhub.it"));

        factory.createCodiceScontoDAO().markAsUsed("STUDY2");
        ctx.seedFileSystemIfEmpty();
        assertFalse(factory.createCodiceScontoDAO().findByCodice("STUDY2").isUtilizzabile());
    }
}
