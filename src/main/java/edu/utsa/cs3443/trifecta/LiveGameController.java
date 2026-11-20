package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.Games;
import edu.utsa.cs3443.trifecta.modules.LiveGame;
import edu.utsa.cs3443.trifecta.modules.Play;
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
 */
public class LiveGameController {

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

    private LiveGame live;
    private Timeline timeline;
    private final XYChart.Series<Number, Number> homeSeries = new XYChart.Series<>();
    private int chartPoints = 0;
    private int speedIndex = 0;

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

    private static String formatPercent(double p) {
        return String.format("%.1f%%", p * 100.0);
    }
}
