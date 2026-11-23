package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.Better;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;

import java.io.IOException;

/**
 * Parent class for the main screens. The menu bar itself is built by NavBar
 * (SceneSwitcher adds it to every screen), so this just holds shared helpers.
 * The goTo... methods also work if you put your own buttons in an FXML.
 */
public abstract class NavController {

    protected Better getUser() {
        return UserStore.getCurrentUser();
    }

    /**
     * Updates the wallet balance in the menu bar
     */
    protected void refreshTopBar() {
        NavBar.refresh();
    }

    /**
     * Switches screens using SceneSwitcher. Returns the new controller (or null on error).
     */
    protected <T> T goTo(Node from, String fxmlFile, String title, double width, double height) {
        try {
            return SceneSwitcher.switchTo(SceneSwitcher.stageOf(from), fxmlFile, title, width, height);
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            return null;
        }
    }

    @FXML
    protected void goToDashboard(ActionEvent event) {
        NavBar.go(SceneSwitcher.stageOf((Node) event.getSource()), "dashboard-screen.fxml", "Dashboard");
    }

    @FXML
    protected void goToMarkets(ActionEvent event) {
        NavBar.go(SceneSwitcher.stageOf((Node) event.getSource()), "markets-screen.fxml", "Markets");
    }

    @FXML
    protected void goToResults(ActionEvent event) {
        NavBar.go(SceneSwitcher.stageOf((Node) event.getSource()), "results-screen.fxml", "Results");
    }

    @FXML
    protected void goToWallet(ActionEvent event) {
        NavBar.go(SceneSwitcher.stageOf((Node) event.getSource()), "wallet-screen.fxml", "Wallet");
    }

    @FXML
    protected void goToProfile(ActionEvent event) {
        NavBar.go(SceneSwitcher.stageOf((Node) event.getSource()), "profile-screen.fxml", "Profile");
    }

    @FXML
    protected void handleLogout(ActionEvent event) {
        UserStore.logout();
        goTo((Node) event.getSource(), "login-screen.fxml", "Login", 400, 350);
    }
}
