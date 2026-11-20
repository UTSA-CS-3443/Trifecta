package edu.utsa.cs3443.trifecta;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * One place for switching screens, so every controller finds FXML files the same way.
 *
 * All FXML files live in: src/main/resources/edu/utsa/cs3443/trifecta/
 * Pass ONLY the file name, e.g. SceneSwitcher.switchTo(stage, "login-screen.fxml", "Login", 400, 350);
 */
public final class SceneSwitcher {

    /** Absolute path (leading slash) to the FXML folder inside resources. */
    private static final String FXML_FOLDER = "/edu/utsa/cs3443/trifecta/";

    private SceneSwitcher() { }

    /**
     * Returns the window that a control (button, label, ...) is in.
     */
    public static Stage stageOf(Node node) {
        return (Stage) node.getScene().getWindow();
    }

    /**
     * Loads an FXML file by name and shows it in the given window.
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
            Parent root = loader.load();
            stage.setScene(new Scene(root, width, height));
            stage.setTitle(title);
            // Lets the caller pass data to the new screen, e.g. which game to show.
            return loader.getController();
        } catch (IOException | RuntimeException e) {
            throw new IOException("Error loading " + fxmlFile + ": " + rootCause(e), e);
        }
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
