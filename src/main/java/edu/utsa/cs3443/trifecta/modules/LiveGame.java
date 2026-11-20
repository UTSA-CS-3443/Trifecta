package edu.utsa.cs3443.trifecta.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A game being "played" one play at a time, starting partway through.
 * Tracks the score, the home team's win probability, and turns that into betting odds.
 *
 * Usage:
 *   LiveGame live = LiveGame.startAtRandomDrive(game, new Random());
 *   while (live.hasNextPlay()) { Play p = live.nextPlay(); ... }
 */
public class LiveGame {

    /** House edge built into the odds (5%), like a sportsbook. */
    public static final double HOUSE_MARGIN = 0.05;

    private final Games game;
    private final List<Play> plays;
    private final int startIndex;
    private final int startDrive;
    private final int totalDrives;

    private int nextIndex;        // index of the next play to run
    private Play lastPlay;        // most recent play that has run (null before the first)
    private int awayScore;
    private int homeScore;
    private double homeWinProb;   // 0.0 - 1.0

    /**
     * Joins the game at the first snap of the given drive.
     */
    public LiveGame(Games game, List<Play> plays, int startDrive) {
        if (game == null || plays == null || plays.isEmpty()) {
            throw new IllegalArgumentException("A game with play-by-play data is required.");
        }
        this.game = game;
        this.plays = plays;
        this.totalDrives = Play.countDrives(plays);
        this.startDrive = Math.max(1, Math.min(startDrive, totalDrives));

        int idx = Play.indexOfDriveStart(plays, this.startDrive);
        this.startIndex = Math.max(idx, 0);
        this.nextIndex = startIndex;

        // The state going into the first play we show = the state after the play before it.
        if (startIndex > 0) {
            Play before = plays.get(startIndex - 1);
            awayScore = before.getAwayScore();
            homeScore = before.getHomeScore();
            lastPlay = before;
        }
        homeWinProb = findWinProbBefore(startIndex);

        game.updateGameStatus(GameStatus.IN_PROGRESS);
    }

    /**
     * Loads the game's plays and joins at a random drive. Leaves at least a couple
     * of drives to watch when the game is long enough.
     *
     * @throws IllegalStateException if the game has no play-by-play data
     */
    public static LiveGame startAtRandomDrive(Games game, Random random) {
        ArrayList<Play> plays = Play.loadPlaysForGame(game.getGamesID());
        if (plays.isEmpty()) {
            throw new IllegalStateException("No play-by-play data for this game.");
        }
        int drives = Play.countDrives(plays);
        int lastStart = (drives > 3) ? drives - 2 : drives;
        int drive = random.nextInt(lastStart) + 1; // 1..lastStart
        return new LiveGame(game, plays, drive);
    }

    // ---------------------------------------------------------------
    // Playing the game
    // ---------------------------------------------------------------

    public boolean hasNextPlay() {
        return nextIndex < plays.size();
    }

    /**
     * Runs the next play and updates the score and win probability.
     * When the last play runs, the game is marked COMPLETED.
     *
     * @return the play that just happened, or null if the game is already over
     */
    public Play nextPlay() {
        if (!hasNextPlay()) {
            return null;
        }
        Play play = plays.get(nextIndex++);
        lastPlay = play;
        awayScore = play.getAwayScore();
        homeScore = play.getHomeScore();
        if (play.hasWinProb()) {
            homeWinProb = play.getHomeWinProb();
        }
        if (!hasNextPlay()) {
            finish();
        }
        return play;
    }

    /**
     * Ends the game using the official final score from gamefile.csv.
     */
    private void finish() {
        awayScore = game.getAwayScore();
        homeScore = game.getHomeScore();
        if (homeScore > awayScore) {
            homeWinProb = 1.0;
        } else if (awayScore > homeScore) {
            homeWinProb = 0.0;
        } else {
            homeWinProb = 0.5;
        }
        game.updateGameStatus(GameStatus.COMPLETED);
    }

    /** Win probability going into play [index]: from the nearest earlier play that has one. */
    private double findWinProbBefore(int index) {
        for (int i = index - 1; i >= 0; i--) {
            if (plays.get(i).hasWinProb()) {
                return plays.get(i).getHomeWinProb();
            }
        }
        // Start of the game: use the first play's value (close to the pregame line).
        for (Play p : plays) {
            if (p.hasWinProb()) {
                return p.getHomeWinProb();
            }
        }
        return 0.5;
    }

    // ---------------------------------------------------------------
    // Odds
    // ---------------------------------------------------------------

    /**
     * Decimal odds for an outcome with the given probability, including the house margin.
     * e.g. 50% -> 1.90, 75% -> 1.27. A $10 bet at 1.90 returns $19.00 if it wins.
     */
    public static double decimalOdds(double probability) {
        double p = Math.max(0.01, Math.min(0.99, probability));
        double odds = 1.0 / (p * (1.0 + HOUSE_MARGIN));
        odds = Math.max(1.01, odds);
        return Math.round(odds * 100.0) / 100.0;
    }

    public double getHomeOdds() {
        return decimalOdds(homeWinProb);
    }

    public double getAwayOdds() {
        return decimalOdds(getAwayWinProb());
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public Games getGame() {
        return game;
    }

    public boolean isFinished() {
        return game.getGameStatus() == GameStatus.COMPLETED;
    }

    public int getAwayScore() {
        return awayScore;
    }

    public int getHomeScore() {
        return homeScore;
    }

    public double getHomeWinProb() {
        return homeWinProb;
    }

    public double getAwayWinProb() {
        return 1.0 - homeWinProb;
    }

    /** The play that just ran (null if nothing has run yet and we joined at kickoff). */
    public Play getLastPlay() {
        return lastPlay;
    }

    /** The play about to happen: its down, distance, clock, etc. describe the current situation. */
    public Play getUpcomingPlay() {
        return hasNextPlay() ? plays.get(nextIndex) : null;
    }

    public int getStartDrive() {
        return startDrive;
    }

    public int getTotalDrives() {
        return totalDrives;
    }

    /**
     * Home win probabilities (0.0 - 1.0) for every play before the joining point,
     * so a chart can show how the game went up to now.
     */
    public List<Double> getWinProbHistory() {
        ArrayList<Double> history = new ArrayList<>();
        for (int i = 0; i < startIndex; i++) {
            if (plays.get(i).hasWinProb()) {
                history.add(plays.get(i).getHomeWinProb());
            }
        }
        return history;
    }
}
