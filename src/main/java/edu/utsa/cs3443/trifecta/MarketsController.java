package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.UncheckedIOException;
import java.util.Random;

/**
 * Controller for markets-screen.fxml
 * Left: games (search by team). Click a game to see its markets on the right:
 * moneyline, spread and total. Pick one, enter a stake, place the bet.
 * Then watch the game live (and keep betting there) or skip to the final.
 *
 * Like the dashboard, nothing here shows dates, weeks or final scores
 * of unplayed games, so users can't look them up.
 */
public class MarketsController extends NavController {

    @FXML private TextField searchField;
    @FXML private CheckBox openOnlyCheck;
    @FXML private ListView<Games> gamesList;
    @FXML private Label countLabel;

    @FXML private Label gameTitleLabel;
    @FXML private Label gameInfoLabel;
    @FXML private ListView<MarketOption> marketsList;
    @FXML private TextField stakeField;
    @FXML private Label payoutLabel;
    @FXML private Label payWithLabel;
    @FXML private Button placeBetButton;
    @FXML private Button watchButton;
    @FXML private Button simButton;
    @FXML private Text messageText;

    private final Random random = new Random();

    @FXML
    public void initialize() {
        refreshTopBar();
        Better user = getUser();
        if (user != null) {
            payWithLabel.setText("Paying with: " + user.getPaymentMethod());
        }

        gamesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Games game, boolean empty) {
                super.updateItem(game, empty);
                setText(empty || game == null ? null : statusTag(game) + game.getGameTeams());
            }
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> fillGamesList());
        openOnlyCheck.selectedProperty().addListener((obs, oldVal, newVal) -> fillGamesList());
        gamesList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldGame, newGame) -> showGame(newGame));
        marketsList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldMarket, newMarket) -> updatePayout());
        stakeField.textProperty().addListener((obs, oldText, newText) -> updatePayout());

        fillGamesList();
    }

    private static String statusTag(Games game) {
        switch (game.getGameStatus()) {
            case IN_PROGRESS: return "[LIVE]  ";
            case COMPLETED:   return "[FINAL]  ";
            case CANCELLED:   return "[CANCELLED]  ";
            default:          return "";
        }
    }

    /**
     * Fills the games list using the search box and "open games only" checkbox
     */
    private void fillGamesList() {
        String search = searchField.getText().trim().toUpperCase();
        boolean openOnly = openOnlyCheck.isSelected();
        gamesList.getItems().clear();

        try {
            for (Games g : Games.getAllGames()) {
                if (openOnly && !BetManager.isOpenForBetting(g)) continue;
                if (!search.isEmpty() && !g.getGameTeams().toUpperCase().contains(search)) continue;
                gamesList.getItems().add(g);
            }
        } catch (UncheckedIOException e) {
            countLabel.setText("Could not load games: " + e.getMessage());
            return;
        }
        countLabel.setText(gamesList.getItems().size() + " games");
    }

    /**
     * Shows the selected game's markets
     */
    private void showGame(Games game) {
        messageText.setText("");
        marketsList.getItems().clear();
        if (game == null) {
            gameTitleLabel.setText("Select a game");
            gameInfoLabel.setText("");
            setButtons(false, false);
            return;
        }

        gameTitleLabel.setText(game.getGameTeams());
        switch (game.getGameStatus()) {
            case SCHEDULED:
                gameInfoLabel.setText("Not started. Pick a market below, or watch it live and bet as it happens.");
                marketsList.getItems().setAll(MarketOption.forGame(game));
                setButtons(true, true);
                break;
            case IN_PROGRESS:
                gameInfoLabel.setText("This game is live. Pre-game markets are closed; skip to the final to settle bets.");
                setButtons(false, true);
                watchButton.setDisable(true);   // the live screen for it was already left
                break;
            default:
                gameInfoLabel.setText("Final: " + game.getAwayTeam() + " " + game.getAwayScore()
                        + " - " + game.getHomeScore() + " " + game.getHomeTeam() + ". See Results.");
                setButtons(false, false);
        }
        updatePayout();
    }

    private void setButtons(boolean canBet, boolean canPlay) {
        placeBetButton.setDisable(!canBet);
        stakeField.setDisable(!canBet);
        watchButton.setDisable(!canPlay);
        simButton.setDisable(!canPlay);
    }

    private void updatePayout() {
        MarketOption option = marketsList.getSelectionModel().getSelectedItem();
        Double stake = parseStake();
        if (option == null || stake == null) {
            payoutLabel.setText("Pick a market and enter a stake");
        } else {
            payoutLabel.setText(String.format("Returns $%.2f if %s wins", stake * option.getOdds(), option.getLabel()));
        }
    }

    /**
     * Runs when "Place Bet" is pressed
     */
    @FXML
    protected void handlePlaceBet(ActionEvent event) {
        Better user = getUser();
        Games game = gamesList.getSelectionModel().getSelectedItem();
        MarketOption option = marketsList.getSelectionModel().getSelectedItem();
        Double stake = parseStake();

        if (user == null) { showError("You are not logged in."); return; }
        if (game == null) { showError("Pick a game first."); return; }
        if (option == null) { showError("Pick a market first."); return; }
        if (stake == null) { showError("Enter a valid stake, e.g. 10 or 25.50"); return; }

        try {
            Bet bet = BetManager.getInstance().placeBet(user, game, option, stake);
            UserStore.saveAll();
            refreshTopBar();
            stakeField.clear();
            messageText.setFill(Color.GREEN);
            messageText.setText(String.format("Bet placed: $%.2f on %s @ %.2f (returns $%.2f if it wins)",
                    stake, option.getLabel(), option.getOdds(), bet.calculatePotentialWinnings()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    /**
     * Runs when "Watch Live" is pressed: opens the live game screen,
     * where the user can keep betting while it plays.
     */
    @FXML
    protected void handleWatchLive(ActionEvent event) {
        Games game = gamesList.getSelectionModel().getSelectedItem();
        if (game == null || game.getGameStatus() != GameStatus.SCHEDULED) {
            showError("Pick a game that hasn't been played yet.");
            return;
        }
        LiveGame live;
        try {
            live = LiveGame.startAtRandomDrive(game, random);
        } catch (UncheckedIOException | IllegalStateException e) {
            showError("Could not start game: " + e.getMessage());
            return;
        }
        LiveGameController controller = goTo((Node) event.getSource(),
                "live-game-screen.fxml", "Trifecta - Live", 820, 760);
        if (controller != null) {
            controller.startGame(live);
        }
    }

    /**
     * Runs when "Skip to Final" is pressed: ends the game instantly and settles every bet on it
     */
    @FXML
    protected void handleSimToFinal(ActionEvent event) {
        Games game = gamesList.getSelectionModel().getSelectedItem();
        if (game == null || !BetManager.isOpenForBetting(game)) {
            showError("Pick a game that hasn't finished.");
            return;
        }
        game.updateGameStatus(GameStatus.COMPLETED);
        int settled = BetManager.getInstance().settleBets(game);
        UserStore.saveAll();
        refreshTopBar();

        gamesList.refresh();
        showGame(game);
        messageText.setFill(Color.GREEN);
        messageText.setText(settled + " bet(s) settled. Open Results to see how they did.");
    }

    private Double parseStake() {
        try {
            double value = Double.parseDouble(stakeField.getText().trim().replace("$", ""));
            return value > 0 ? Math.round(value * 100) / 100.0 : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showError(String message) {
        messageText.setFill(Color.FIREBRICK);
        messageText.setText(message);
    }
}
