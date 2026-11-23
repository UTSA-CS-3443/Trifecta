package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.format.DateTimeFormatter;

/**
 * Controller for results-screen.fxml
 * Top: games that have been played in the app. Click one to see how every market settled.
 * Bottom: the user's bets and payouts.
 */
public class ResultsController extends NavController {

    // played games
    @FXML private TableView<Games> gamesTable;
    @FXML private TableColumn<Games, String> matchupCol;
    @FXML private TableColumn<Games, String> finalCol;
    @FXML private TableColumn<Games, String> winnerCol;
    @FXML private TableColumn<Games, String> pointsCol;

    // market results for the selected game
    @FXML private Label marketResultsTitle;
    @FXML private ListView<String> marketResultsList;

    // my bets
    @FXML private TableView<Bet> betsTable;
    @FXML private TableColumn<Bet, String> betPlacedCol;
    @FXML private TableColumn<Bet, String> betGameCol;
    @FXML private TableColumn<Bet, String> betPickCol;
    @FXML private TableColumn<Bet, String> betOddsCol;
    @FXML private TableColumn<Bet, String> betStakeCol;
    @FXML private TableColumn<Bet, String> betStatusCol;
    @FXML private TableColumn<Bet, String> betPayoutCol;
    @FXML private Label summaryLabel;

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("MM/dd h:mm a");

    @FXML
    public void initialize() {
        refreshTopBar();

        // ---- played games ----
        matchupCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGameTeams()));
        finalCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFinalScore()));
        winnerCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().determineWinner()));
        pointsCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getHomeScore() + c.getValue().getAwayScore())));

        for (Games g : Games.getAllGames()) {
            if (g.getGameStatus() == GameStatus.COMPLETED) {
                gamesTable.getItems().add(g);
            }
        }
        gamesTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldGame, newGame) -> showMarketResults(newGame));

        // ---- my bets ----
        betPlacedCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateAndTime() == null ? "" : c.getValue().getDateAndTime().format(TIME)));
        betGameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGames().getGameTeams()));
        betPickCol.setCellValueFactory(c -> new SimpleStringProperty(MarketOption.describe(c.getValue().getSelection())));
        betOddsCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBetOdds()));
        betStakeCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%.2f", c.getValue().calculateBetsPlaced())));
        betStatusCol.setCellValueFactory(c -> new SimpleStringProperty(statusText(c.getValue())));
        betPayoutCol.setCellValueFactory(c -> new SimpleStringProperty(payoutText(c.getValue())));

        // green WON, red LOST
        betStatusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                setText(empty ? null : status);
                if (empty || status == null) setStyle("");
                else if (status.equals("WON")) setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                else if (status.equals("LOST")) setStyle("-fx-text-fill: firebrick; -fx-font-weight: bold;");
                else setStyle("-fx-text-fill: #b7791f;");
            }
        });

        Better user = getUser();
        if (user != null) {
            betsTable.getItems().setAll(user.getBetHistory());
            double net = user.getNetProfit();
            summaryLabel.setText(String.format("Won %d  |  Lost %d  |  Pending %d  |  Net %s$%.2f",
                    user.countBets(BetStatus.WON), user.countBets(BetStatus.LOST),
                    user.countBets(BetStatus.PENDING), net < 0 ? "-" : "+", Math.abs(net)));
        }

        if (!gamesTable.getItems().isEmpty()) {
            gamesTable.getSelectionModel().selectLast();   // most recently played
        }
    }

    private void showMarketResults(Games game) {
        marketResultsList.getItems().clear();
        if (game == null) {
            marketResultsTitle.setText("Market results");
            return;
        }
        marketResultsTitle.setText("Market results: " + game.getAwayTeam() + " " + game.getAwayScore()
                + " - " + game.getHomeScore() + " " + game.getHomeTeam());
        for (MarketOption option : MarketOption.forGame(game)) {
            BetStatus result = MarketOption.result(option.getSelection(), game);
            String outcome = result == BetStatus.CANCELLED ? "PUSH" : result.toString();
            marketResultsList.getItems().add(String.format("%-28s %s", option.toString().trim(), outcome));
        }
    }

    private static String statusText(Bet bet) {
        return bet.getBetStatus() == BetStatus.CANCELLED ? "REFUNDED" : bet.getBetStatus().toString();
    }

    private static String payoutText(Bet bet) {
        switch (bet.getBetStatus()) {
            case WON:       return String.format("$%.2f", bet.calculatePotentialWinnings());
            case CANCELLED: return String.format("$%.2f (refund)", bet.calculateBetsPlaced());
            case LOST:      return "$0.00";
            default:        return String.format("(returns $%.2f)", bet.calculatePotentialWinnings());
        }
    }
}
