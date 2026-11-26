package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class LiveGameTest {

    private static final double DELTA = 0.001;

    private Games game;
    private List<Play> plays;
    int nextPlayId;

    private Play makePlay(int drive, int away, int home, Double winProb) {
        double prob = (winProb == null) ? Double.NaN : winProb;
        return new Play(
                "G001", nextPlayId++, drive, 1, "15:00", "DAL", "PHI", 1,
                10, "DAL 25", "run", 5, home, away, prob, "Test play"
        );
    }

    private Games createGame(int homeScore, int awayScore) {
        return new Games("G001", 2026, 1, "REG", "2026-09-10",
                "DAL", "PHI", homeScore, awayScore,
                -3.5, 45.5, 0.55, 0, 0, 0, 0, 0);
    }

    private List<Play> createPlays() {
        List<Play> list = new ArrayList<>();
        list.add(makePlay(1, 0, 0, 0.50));
        list.add(makePlay(1, 0, 7, 0.60));
        list.add(makePlay(2, 7, 7, 0.45));
        list.add(makePlay(3, 7, 14, 0.70));
        return list;
    }

    @BeforeEach
    void setUp() {
        game = createGame(21, 10);
        plays = createPlays();
    }

    @Test
    void constructorRejectsNullGame() {
        assertThrows(IllegalArgumentException.class,
                () -> new LiveGame(null, plays, 1));
    }

    @Test
    void constructorRejectsNullPlays() {
        assertThrows(IllegalArgumentException.class,
                () -> new LiveGame(game, null, 1));
    }

    @Test
    void constructorRejectsEmptyPlays() {
        assertThrows(IllegalArgumentException.class,
                () -> new LiveGame(game, new ArrayList<Play>(), 1));
    }

    @Test
    void constructorMarksGameInProgress() {
        new LiveGame(game, plays, 1);
        assertEquals(GameStatus.IN_PROGRESS, game.getGameStatus());
    }

    @Test
    void constructorStoresGame() {
        LiveGame live = new LiveGame(game, plays, 1);
        assertSame(game, live.getGame());
    }

    @Test
    void startDriveBelowOneIsClampedToOne() {
        LiveGame live = new LiveGame(game, plays, 0);
        assertEquals(1, live.getStartDrive());
    }

    @Test
    void startDriveAboveTotalIsClampedToTotal() {
        LiveGame live = new LiveGame(game, plays, 99);
        assertEquals(live.getTotalDrives(), live.getStartDrive());
    }

    @Test
    void startingAtDriveOneHasNoLastPlayAndZeroScore() {
        LiveGame live = new LiveGame(game, plays, 1);
        assertNull(live.getLastPlay());
        assertEquals(0, live.getAwayScore());
        assertEquals(0, live.getHomeScore());
    }

    @Test
    void startingAtDriveOneUsesFirstWinProb() {
        LiveGame live = new LiveGame(game, plays, 1);
        assertEquals(0.50, live.getHomeWinProb(), DELTA);
        assertEquals(0.50, live.getAwayWinProb(), DELTA);
    }

    @Test
    void hasNextPlayTrueAtStart() {
        assertTrue(new LiveGame(game, plays, 1).hasNextPlay());
    }

    @Test
    void upcomingPlayIsFirstPlayAtStart() {
        LiveGame live = new LiveGame(game, plays, 1);
        assertSame(plays.get(0), live.getUpcomingPlay());
    }

    @Test
    void winProbHistoryEmptyWhenStartingAtBeginning() {
        assertTrue(new LiveGame(game, plays, 1).getWinProbHistory().isEmpty());
    }

    @Test
    void nextPlayReturnsPlaysInOrder() {
        LiveGame live = new LiveGame(game, plays, 1);
        assertSame(plays.get(0), live.nextPlay());
        assertSame(plays.get(1), live.nextPlay());
    }

    @Test
    void nextPlayUpdatesLastPlay() {
        LiveGame live = new LiveGame(game, plays, 1);
        Play p = live.nextPlay();
        assertSame(p, live.getLastPlay());
    }

    @Test
    void nextPlayUpdatesScores() {
        LiveGame live = new LiveGame(game, plays, 1);
        live.nextPlay();   // 0-0
        live.nextPlay();   // away 0, home 7
        assertEquals(0, live.getAwayScore());
        assertEquals(7, live.getHomeScore());
    }

    @Test
    void nextPlayUpdatesWinProb() {
        LiveGame live = new LiveGame(game, plays, 1);
        live.nextPlay();
        live.nextPlay();
        assertEquals(0.60, live.getHomeWinProb(), DELTA);
        assertEquals(0.40, live.getAwayWinProb(), DELTA);
    }

    @Test
    void playWithoutWinProbKeepsPreviousValue() {
        List<Play> list = new ArrayList<>();
        list.add(makePlay(1, 0, 0, 0.50));
        list.add(makePlay(1, 0, 3, null));
        list.add(makePlay(2, 0, 3, 0.55));
        LiveGame live = new LiveGame(createGame(3, 0), list, 1);

        live.nextPlay();
        live.nextPlay();
        assertEquals(0.50, live.getHomeWinProb(), DELTA);
    }

    @Test
    void upcomingPlayAdvancesAfterNextPlay() {
        LiveGame live = new LiveGame(game, plays, 1);
        live.nextPlay();
        assertSame(plays.get(1), live.getUpcomingPlay());
    }

    @Test
    void gameNotFinishedUntilLastPlay() {
        LiveGame live = new LiveGame(game, plays, 1);
        live.nextPlay();
        assertFalse(live.isFinished());
        assertTrue(live.hasNextPlay());
    }

    private LiveGame playToEnd(Games g, List<Play> list) {
        LiveGame live = new LiveGame(g, list, 1);
        while (live.hasNextPlay()) {
            live.nextPlay();
        }
        return live;
    }

    @Test
    void finishingMarksGameCompleted() {
        LiveGame live = playToEnd(game, plays);
        assertTrue(live.isFinished());
        assertEquals(GameStatus.COMPLETED, game.getGameStatus());
    }

    @Test
    void finishingUsesOfficialFinalScore() {
        LiveGame live = playToEnd(game, plays);
        assertEquals(10, live.getAwayScore());
        assertEquals(21, live.getHomeScore());
    }

    @Test
    void homeWinGivesHomeWinProbOfOne() {
        LiveGame live = playToEnd(createGame(21, 10), createPlays());
        assertEquals(1.0, live.getHomeWinProb(), DELTA);
    }

    @Test
    void awayWinGivesHomeWinProbOfZero() {
        LiveGame live = playToEnd(createGame(10, 21), createPlays());
        assertEquals(0.0, live.getHomeWinProb(), DELTA);
    }

    @Test
    void tieGivesHomeWinProbOfHalf() {
        LiveGame live = playToEnd(createGame(17, 17), createPlays());
        assertEquals(0.5, live.getHomeWinProb(), DELTA);
    }

    @Test
    void nextPlayReturnsNullAfterGameEnds() {
        LiveGame live = playToEnd(game, plays);
        assertFalse(live.hasNextPlay());
        assertNull(live.nextPlay());
        assertNull(live.getUpcomingPlay());
    }

    @Test
    void finishedGameDeterminesWinner() {
        playToEnd(game, plays);
        assertEquals("DAL", game.determineWinner());
    }

    @Test
    void houseMarginIsFivePercent() {
        assertEquals(0.05, LiveGame.HOUSE_MARGIN, DELTA);
    }

    @Test
    void decimalOddsForEvenProbability() {
        assertEquals(1.90, LiveGame.decimalOdds(0.50), DELTA);
    }

    @Test
    void decimalOddsForUnderdog() {
        assertEquals(3.81, LiveGame.decimalOdds(0.25), DELTA);
    }

    @Test
    void decimalOddsForFavorite() {
        assertEquals(1.27, LiveGame.decimalOdds(0.75), DELTA);
    }

    @Test
    void decimalOddsClampsLowProbability() {
        assertEquals(95.24, LiveGame.decimalOdds(0.0), DELTA);
        assertEquals(LiveGame.decimalOdds(0.01), LiveGame.decimalOdds(-1.0), DELTA);
    }

    @Test
    void decimalOddsClampsHighProbability() {
        assertEquals(1.01, LiveGame.decimalOdds(1.0), DELTA);
        assertEquals(1.01, LiveGame.decimalOdds(5.0), DELTA);
    }

    @Test
    void oddsAlwaysAtLeastOnePointZeroOne() {
        assertTrue(LiveGame.decimalOdds(0.99) >= 1.01);
    }

    @Test
    void higherProbabilityMeansLowerOdds() {
        assertTrue(LiveGame.decimalOdds(0.8) < LiveGame.decimalOdds(0.2));
    }

    @Test
    void homeAndAwayOddsMatchWinProbs() {
        LiveGame live = new LiveGame(game, plays, 1);   // home win prob 0.50
        assertEquals(LiveGame.decimalOdds(live.getHomeWinProb()), live.getHomeOdds(), DELTA);
        assertEquals(LiveGame.decimalOdds(live.getAwayWinProb()), live.getAwayOdds(), DELTA);
    }

    @Test
    void oddsAfterHomeWinReflectCertainty() {
        LiveGame live = playToEnd(createGame(21, 10), createPlays());
        assertEquals(1.01, live.getHomeOdds(), DELTA);    // home prob 1.0 clamps to 0.99
        assertEquals(95.24, live.getAwayOdds(), DELTA);   // away prob 0.0 clamps to 0.01
    }

}
