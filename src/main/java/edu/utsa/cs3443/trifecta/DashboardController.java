package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.BetManager;
import edu.utsa.cs3443.trifecta.modules.Games;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Controller for dashboard-screen.fxml
 */
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private ListView<String> gamesList;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + UserStore.getCurrentUser().getUserName() + "!");

        BetManager manager = new BetManager(null, null, null);
        try {
            manager.loadGames("data/games.csv");
            for (Games game : manager.findAvailableGames()) {
                gamesList.getItems().add(game.getGameTeams() + " - " + game.getGameDate());
            }
        } catch (UncheckedIOException | IllegalArgumentException e) {
            messageLabel.setText("Could not load games.");
        }
    }

    /**
     * Runs when the "Logout" button is pressed.
     */
    @FXML
    protected void handleLogout(ActionEvent event) {
        UserStore.logout();
        try {
            FXMLLoader loader = new FXMLLoader(TrifectaApplication.class.getResource("login-screen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 350);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Login");
            stage.setScene(scene);
        } catch (IOException e) {
            messageLabel.setText("Could not open the login screen.");
            e.printStackTrace();
        }
    }
}
