package edu.utsa.cs3443.trifecta;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Set;

/**
 * One place for switching screens, so every controller finds FXML files the same way.
 *
 * All FXML files live in: src/main/resources/edu/utsa/cs3443/trifecta/
 * Pass ONLY the file name, e.g. SceneSwitcher.switchTo(stage, "login-screen.fxml", "Login", 400, 350);
 *
 * Two things happen automatically:
 *  1. Every screen except login/sign-up gets the black TRIFECTA menu bar on top (see NavBar).
 *  2. The window keeps ONE Scene and only swaps its contents, so full screen / maximized
 *     stays on when you change screens. F11 toggles full screen on any screen.
 */
public final class SceneSwitcher {

    /** Absolute path (leading slash) to the FXML folder inside resources. */
    private static final String FXML_FOLDER = "/edu/utsa/cs3443/trifecta/";

    /** Screens that should NOT get the menu bar (nobody is logged in yet). */
    private static final Set<String> NO_MENU_BAR = Set.of("login-screen.fxml", "signup-screen.fxml");

    /**
     * A controller can implement this to clean up when the user leaves its screen
     * (e.g. the live game stops its timer).
     */
    public interface OnLeave {
        void onLeave();
    }

    /** Controller of the screen currently showing. */
    private static Object currentController;

    private SceneSwitcher() { }

    /**
     * Returns the window that a control (button, label, ...) is in.
     */
    public static Stage stageOf(Node node) {
        return (Stage) node.getScene().getWindow();
    }

    /**
     * Loads an FXML file by name and shows it in the given window.
     * width/height are the size used when the window is NOT full screen or maximized
     * (the menu bar's height is added automatically).
     * Returns the new screen's controller (callers can ignore it).
     *
     * @throws IOException with a readable message if the file is missing or fails to load
     */
    public static <T> T switchTo(Stage stage, String fxmlFile, String title, double width, double height)
            throws IOException {
        String path = FXML_FOLDER + fxmlFile;
        URL url = SceneSwitcher.class.getResource(path);
        if (url == null) {
            throw new IOException("Can't find " + path
                    + ". Is " + fxmlFile + " in src/main/resources/edu/utsa/cs3443/trifecta/ ?");
        }
        try {
            FXMLLoader loader = new FXMLLoader(url);
            Parent page = loader.load();

            Parent root = page;
            if (!NO_MENU_BAR.contains(fxmlFile)) {
                root = NavBar.wrap(page, stage, fxmlFile);
                height += NavBar.HEIGHT;
            }

            leaveCurrentScreen();
            show(stage, root, width, height);
            stage.setTitle(title);

            currentController = loader.getController();
            // Lets the caller pass data to the new screen, e.g. which game to show.
            return loader.getController();
        } catch (IOException | RuntimeException e) {
            throw new IOException("Error loading " + fxmlFile + ": " + rootCause(e), e);
        }
    }

    /**
     * Puts the new screen in the window.
     * Reusing the same Scene (instead of stage.setScene(new Scene(...))) is what keeps
     * full screen and maximized from turning off on every screen change.
     */
    private static void show(Stage stage, Parent root, double width, double height) {
        Scene scene = stage.getScene();
        if (scene == null) {
            // very first screen
            scene = new Scene(root, width, height);
            stage.setScene(scene);
            setUpWindow(stage, scene);
            return;
        }
        setUpWindow(stage, scene);

        // size of the window's borders/title bar (window size minus the inside)
        double borderWidth = stage.getWidth() - scene.getWidth();
        double borderHeight = stage.getHeight() - scene.getHeight();

        scene.setRoot(root);

        // only resize a normal window; leave full screen / maximized alone
        if (!stage.isFullScreen() && !stage.isMaximized()
                && !Double.isNaN(borderWidth) && !Double.isNaN(borderHeight)) {
            stage.setWidth(width + borderWidth);
            stage.setHeight(height + borderHeight);
        }
    }

    /**
     * One-time setup per window: F11 toggles full screen, and a friendlier exit hint.
     */
    private static void setUpWindow(Stage stage, Scene scene) {
        if (scene.getProperties().containsKey("trifecta.setup")) {
            return;
        }
        scene.getProperties().put("trifecta.setup", true);
        stage.setFullScreenExitHint("Press ESC or F11 to exit full screen");
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) {
                stage.setFullScreen(!stage.isFullScreen());
                e.consume();
            }
        });
    }

    /**
     * Lets the old screen clean up before it's replaced.
     */
    private static void leaveCurrentScreen() {
        if (currentController instanceof OnLeave) {
            ((OnLeave) currentController).onLeave();
        }
        currentController = null;
    }

    /**
     * Digs out the real error message (FXML errors are often wrapped several layers deep).
     */
    public static String rootCause(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getClass().getSimpleName() + (t.getMessage() != null ? " - " + t.getMessage() : "");
    }
}
