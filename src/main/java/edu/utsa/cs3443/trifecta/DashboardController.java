package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.GameStatus;
import edu.utsa.cs3443.trifecta.modules.Games;
import edu.utsa.cs3443.trifecta.modules.LiveGame;
import edu.utsa.cs3443.trifecta.modules.User;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Random;

/**
 * Controller for dashboard-screen.fxml.
 * Lists the games (without dates, weeks or final scores, so they can't be looked up)
 * and opens a live game.
 * Extends NavController so its menu buttons (Markets, Results, Wallet, Profile) work.
 */
public class DashboardController extends NavController {

    @FXML private Label welcomeLabel;
    @FXML private Label countLabel;
    @FXML private TableView<Games> gamesTable;
    @FXML private TableColumn<Games, String> matchupColumn;
    @FXML private TableColumn<Games, String> spreadColumn;
    @FXML private TableColumn<Games, String> statusColumn;
    @FXML private TableColumn<Games, String> resultColumn;

    private final Random random = new Random();
    private ArrayList<Games> games = new ArrayList<>();

    /**
     * Runs automatically after the FXML is loaded.
     */
    @FXML
    public void initialize() {
        User user = UserStore.getCurrentUser();
        welcomeLabel.setText("Welcome, " + (user != null ? user.getUserName() : "guest") + "!");

        // Lambdas instead of PropertyValueFactory, so no extra module-info "opens" is needed.
        matchupColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGameTeams()));
        spreadColumn.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getSpreadLine())));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGameStatus().toString()));
        // The result only appears once the game has been played in the app.
        resultColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getGameStatus() == GameStatus.COMPLETED ? c.getValue().getFinalScore() : "—"));

        try {
            games = Games.getAllGames();
            gamesTable.setItems(FXCollections.observableArrayList(games));
            countLabel.setText(games.size() + " games available");
        } catch (UncheckedIOException e) {
            countLabel.setText("Could not load games: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Runs when "Random Live Game" is pressed: picks a game that hasn't been played yet.
     */
    @FXML
    protected void handleRandomGame(ActionEvent event) {
        ArrayList<Games> available = new ArrayList<>();
        for (Games g : games) {
            if (g.getGameStatus() == GameStatus.SCHEDULED) {
                available.add(g);
            }
        }
        if (available.isEmpty()) {
            countLabel.setText("Every game has been played!");
            return;
        }
        openLiveGame(available.get(random.nextInt(available.size())));
    }

    /**
     * Runs when "Watch Selected" is pressed.
     */
    @FXML
    protected void handleWatchSelected(ActionEvent event) {
        Games selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            countLabel.setText("Select a game in the table first.");
            return;
        }
        if (selected.getGameStatus() != GameStatus.SCHEDULED) {
            countLabel.setText("That game has already been played. Pick another one.");
            return;
        }
        openLiveGame(selected);
    }

    private void openLiveGame(Games game) {
        LiveGame live;
        try {
            live = LiveGame.startAtRandomDrive(game, random);
        } catch (UncheckedIOException | IllegalStateException e) {
            countLabel.setText("Could not start game: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        try {
            LiveGameController controller = SceneSwitcher.switchTo(
                    SceneSwitcher.stageOf(countLabel), "live-game-screen.fxml", "Trifecta - Live", 820, 760);
            controller.startGame(live);
        } catch (IOException e) {
            countLabel.setText(e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Runs when the "Log Out" button is pressed.
     */
    @FXML
    protected void handleLogout(ActionEvent event) {
        UserStore.logout();
        try {
            SceneSwitcher.switchTo(SceneSwitcher.stageOf(countLabel), "login-screen.fxml", "Login", 400, 350);
        } catch (IOException e) {
            countLabel.setText(e.getMessage());
            e.printStackTrace();
        }
    }
}
