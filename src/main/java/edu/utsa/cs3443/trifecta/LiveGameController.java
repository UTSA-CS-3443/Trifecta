package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.Bet;
import edu.utsa.cs3443.trifecta.modules.BetManager;
import edu.utsa.cs3443.trifecta.modules.BetStatus;
import edu.utsa.cs3443.trifecta.modules.Better;
import edu.utsa.cs3443.trifecta.modules.Games;
import edu.utsa.cs3443.trifecta.modules.LiveGame;
import edu.utsa.cs3443.trifecta.modules.MarketOption;
import edu.utsa.cs3443.trifecta.modules.Play;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Controller for live-game-screen.fxml.
 * Plays a game forward one play at a time, showing the score, situation,
 * win probability and odds as they change.
 *
 * Open it with: LiveGameController c = SceneSwitcher.switchTo(...); c.startGame(liveGame);
 *
 * Nothing on this screen shows the date, season or week, so users can't look the game up.
 *
 * Live betting: the user picks a team, enters a stake and presses "Place Bet".
 * The bet locks in the odds showing at that moment. When the game ends,
 * every bet on it is settled and winnings go to the wallet.
 */
public class LiveGameController implements SceneSwitcher.OnLeave {

    /** Seconds between plays at 1x speed. */
    private static final double SECONDS_PER_PLAY = 1.5;
    private static final int[] SPEEDS = {1, 2, 4, 8};

    @FXML private Label statusLabel;
    @FXML private Button pauseButton;
    @FXML private Button speedButton;
    @FXML private Label awayTeamLabel;
    @FXML private Label awayScoreLabel;
    @FXML private Label homeTeamLabel;
    @FXML private Label homeScoreLabel;
    @FXML private Label clockLabel;
    @FXML private Label situationLabel;
    @FXML private ColumnConstraints awayBarColumn;
    @FXML private ColumnConstraints homeBarColumn;
    @FXML private Label awayProbLabel;
    @FXML private Label homeProbLabel;
    @FXML private LineChart<Number, Number> winProbChart;
    @FXML private NumberAxis playAxis;
    @FXML private NumberAxis probAxis;
    @FXML private ListView<String> playFeed;

    // ---- live betting panel ----
    @FXML private Label liveBalanceLabel;
    @FXML private RadioButton awayPickRadio;
    @FXML private RadioButton homePickRadio;
    @FXML private TextField liveStakeField;
    @FXML private Button liveBetButton;
    @FXML private Label liveBetMessage;
    @FXML private ListView<String> myBetsList;

    private LiveGame live;
    private Timeline timeline;
    private final XYChart.Series<Number, Number> homeSeries = new XYChart.Series<>();
    private int chartPoints = 0;
    private int speedIndex = 0;
    private boolean betsSettled = false;

    /**
     * Called by the dashboard right after this screen loads.
     */
    public void startGame(LiveGame liveGame) {
        this.live = liveGame;
        Games game = live.getGame();

        awayTeamLabel.setText(game.getAwayTeam());
        homeTeamLabel.setText(game.getHomeTeam());
        probAxis.setLabel(game.getHomeTeam() + " win %");

        // Chart: fill in the game so far, then keep adding as plays happen.
        winProbChart.getData().add(homeSeries);
        for (double p : live.getWinProbHistory()) {
            addChartPoint(p);
        }
        addChartPoint(live.getHomeWinProb());
        if (homeSeries.getNode() != null) {
            homeSeries.getNode().setStyle("-fx-stroke: #d6455a; -fx-stroke-width: 2px;");
        }

        ToggleGroup pickGroup = new ToggleGroup();
        awayPickRadio.setToggleGroup(pickGroup);
        homePickRadio.setToggleGroup(pickGroup);
        refreshBets();

        playFeed.getItems().add("Joined at drive " + live.getStartDrive()
                + " of " + live.getTotalDrives() + ".");
        Play last = live.getLastPlay();
        if (last != null) {
            playFeed.getItems().add(0, "Last play: " + last.getDescription());
        }
        refresh();

        timeline = new Timeline(new KeyFrame(Duration.seconds(SECONDS_PER_PLAY), e -> step()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * Runs one play and updates the screen.
     */
    private void step() {
        if (live == null || !live.hasNextPlay()) {
            endGame();
            return;
        }
        Play play = live.nextPlay();
        addPlayToFeed(play);
        addChartPoint(live.getHomeWinProb());
        refresh();
        if (live.isFinished()) {
            endGame();
        }
    }

    private void addPlayToFeed(Play play) {
        String prefix = play.getQuarterLabel() + " " + play.getTime();
        String dd = play.getDownAndDistance();
        if (!dd.isEmpty()) {
            prefix += "  " + play.getPosTeam() + " " + dd;
        }
        playFeed.getItems().add(0, prefix + "  —  " + play.getDescription());
    }

    private void addChartPoint(double homeWinProb) {
        homeSeries.getData().add(new XYChart.Data<>(chartPoints++, homeWinProb * 100.0));
    }

    /**
     * Copies the current game state onto the labels and probability bar.
     */
    private void refresh() {
        Games game = live.getGame();
        awayScoreLabel.setText(String.valueOf(live.getAwayScore()));
        homeScoreLabel.setText(String.valueOf(live.getHomeScore()));

        Play upcoming = live.getUpcomingPlay();
        if (upcoming != null) {
            clockLabel.setText(upcoming.getQuarterLabel() + " " + upcoming.getTime());
            String situation = upcoming.getPosTeam() + " ball";
            if (!upcoming.getDownAndDistance().isEmpty()) {
                situation += "  ·  " + upcoming.getDownAndDistance();
            }
            if (!upcoming.getYardLine().isEmpty()) {
                situation += " at " + upcoming.getYardLine();
            }
            situationLabel.setText(situation);
        }

        double away = live.getAwayWinProb();
        double home = live.getHomeWinProb();
        awayBarColumn.setPercentWidth(away * 100.0);
        homeBarColumn.setPercentWidth(home * 100.0);

        // live betting choices show the current odds
        awayPickRadio.setText(game.getAwayTeam() + " to win  @ " + String.format("%.2f", live.getAwayOdds()));
        homePickRadio.setText(game.getHomeTeam() + " to win  @ " + String.format("%.2f", live.getHomeOdds()));
        boolean closed = live.isFinished();
        awayPickRadio.setDisable(closed);
        homePickRadio.setDisable(closed);
        liveStakeField.setDisable(closed);
        liveBetButton.setDisable(closed);

        if (live.isFinished()) {
            awayProbLabel.setText(game.getAwayTeam() + " " + formatPercent(away));
            homeProbLabel.setText(game.getHomeTeam() + " " + formatPercent(home));
        } else {
            awayProbLabel.setText(game.getAwayTeam() + " " + formatPercent(away)
                    + "  ·  Odds " + String.format("%.2f", live.getAwayOdds()));
            homeProbLabel.setText(game.getHomeTeam() + " " + formatPercent(home)
                    + "  ·  Odds " + String.format("%.2f", live.getHomeOdds()));
        }
    }

    private void endGame() {
        if (timeline != null) {
            timeline.stop();
        }
        Games game = live.getGame();
        String winner = game.determineWinner();
        statusLabel.setText("FINAL");
        statusLabel.setStyle("-fx-text-fill: #444; -fx-font-weight: bold;");
        clockLabel.setText("FINAL");
        situationLabel.setText(winner.equals("TIE") ? "Tie game" : winner + " win");
        pauseButton.setDisable(true);
        speedButton.setDisable(true);
        refresh();
        settleBets();
    }

    // ---------------------------------------------------------------
    // Live betting
    // ---------------------------------------------------------------

    /**
     * Runs when "Place Bet" is pressed on the live screen.
     * The bet gets the odds showing right now.
     */
    @FXML
    protected void handleLiveBet(ActionEvent event) {
        Better user = UserStore.getCurrentUser();
        if (user == null) {
            showBetMessage("You are not logged in.", true);
            return;
        }
        if (live == null || live.isFinished()) {
            showBetMessage("Betting is closed - the game is over.", true);
            return;
        }
        Games game = live.getGame();
        String team;
        double odds;
        if (awayPickRadio.isSelected()) {
            team = game.getAwayTeam();
            odds = live.getAwayOdds();
        } else if (homePickRadio.isSelected()) {
            team = game.getHomeTeam();
            odds = live.getHomeOdds();
        } else {
            showBetMessage("Pick a team first.", true);
            return;
        }

        double stake;
        try {
            stake = Double.parseDouble(liveStakeField.getText().trim().replace("$", ""));
        } catch (NumberFormatException e) {
            showBetMessage("Enter a stake, e.g. 10", true);
            return;
        }

        try {
            Bet bet = BetManager.getInstance().placeBet(user, game, MarketOption.moneyline(team, odds), stake);
            UserStore.saveAll();
            liveStakeField.clear();
            showBetMessage(String.format("Locked in: $%.2f on %s @ %.2f (returns $%.2f)",
                    bet.calculateBetsPlaced(), team, odds, bet.calculatePotentialWinnings()), false);
            refreshBets();
        } catch (IllegalStateException | IllegalArgumentException e) {
            showBetMessage(e.getMessage(), true);
        }
    }

    /**
     * Settles every bet on this game once it's over (only runs once).
     */
    private void settleBets() {
        if (betsSettled || live == null || !live.isFinished()) {
            return;
        }
        betsSettled = true;
        try {
            BetManager.getInstance().settleBets(live.getGame());
            UserStore.saveAll();
        } catch (IllegalStateException e) {
            showBetMessage("Could not settle bets: " + e.getMessage(), true);
            return;
        }
        refreshBets();

        Better user = UserStore.getCurrentUser();
        if (user == null) return;
        double returned = 0;
        int count = 0;
        for (Bet bet : BetManager.getInstance().findBets(user, live.getGame())) {
            count++;
            if (bet.getBetStatus() == BetStatus.WON) returned += bet.calculatePotentialWinnings();
            if (bet.getBetStatus() == BetStatus.CANCELLED) returned += bet.calculateBetsPlaced();
        }
        if (count > 0) {
            showBetMessage(String.format("Game over! Your bets returned $%.2f.", returned), returned == 0);
        }
    }

    /**
     * Shows the wallet balance and this user's bets on this game
     */
    private void refreshBets() {
        Better user = UserStore.getCurrentUser();
        if (user == null || live == null) return;
        liveBalanceLabel.setText(String.format("Wallet: $%.2f", user.getWallet().getBalance()));
        NavBar.refresh();   // keep the menu bar's balance in sync

        myBetsList.getItems().clear();
        for (Bet bet : BetManager.getInstance().findBets(user, live.getGame())) {
            myBetsList.getItems().add(String.format("%s  $%.2f @ %s  -  %s",
                    MarketOption.describe(bet.getSelection()), bet.calculateBetsPlaced(),
                    bet.getBetOdds(), bet.getBetStatus() == BetStatus.CANCELLED ? "REFUNDED" : bet.getBetStatus()));
        }
        if (myBetsList.getItems().isEmpty()) {
            myBetsList.getItems().add("No bets on this game yet.");
        }
    }

    private void showBetMessage(String message, boolean isError) {
        liveBetMessage.setStyle(isError ? "-fx-text-fill: firebrick;" : "-fx-text-fill: green;");
        liveBetMessage.setText(message);
    }

    // ---------------------------------------------------------------
    // Buttons
    // ---------------------------------------------------------------

    @FXML
    protected void handlePause(ActionEvent event) {
        if (timeline == null || live.isFinished()) {
            return;
        }
        if (timeline.getStatus() == Animation.Status.RUNNING) {
            timeline.pause();
            pauseButton.setText("Resume");
            statusLabel.setText("PAUSED");
        } else {
            timeline.play();
            pauseButton.setText("Pause");
            statusLabel.setText("LIVE");
        }
    }

    @FXML
    protected void handleSpeed(ActionEvent event) {
        speedIndex = (speedIndex + 1) % SPEEDS.length;
        if (timeline != null) {
            timeline.setRate(SPEEDS[speedIndex]);
        }
        speedButton.setText("Speed: " + SPEEDS[speedIndex] + "x");
    }

    @FXML
    protected void handleSimToEnd(ActionEvent event) {
        if (live == null) {
            return;
        }
        while (live.hasNextPlay()) {
            step();
        }
        endGame();
    }

    @FXML
    protected void handleBack(ActionEvent event) {
        if (timeline != null) {
            timeline.stop(); // otherwise it keeps running in the background
        }
        try {
            SceneSwitcher.switchTo(SceneSwitcher.stageOf((Node) event.getSource()),
                    "dashboard-screen.fxml", "Trifecta - Dashboard", 800, 550);
        } catch (IOException e) {
            playFeed.getItems().add(0, e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Called by SceneSwitcher when the user leaves this screen (menu bar or Back),
     * so the game doesn't keep playing in the background.
     */
    @Override
    public void onLeave() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    private static String formatPercent(double p) {
        return String.format("%.1f%%", p * 100.0);
    }
}
