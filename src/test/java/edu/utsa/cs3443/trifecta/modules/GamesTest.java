package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class GamesTest {

    private static final double DELTA = 0.001;

    private Games game;

    @BeforeEach
    void setUp() {
        game = new Games("G001", 2026, 1, "REG", "2026-09-10",
                "DAL", "PHI", 24, 17,
                -3.5, 45.5, 0.55,
                3, 1, 2, 10, 120);
    }

    private String[] validRow() {
        return new String[] {
                "G001", "2026", "1", "REG", "2026-09-10",
                "DAL", "PHI", "24", "17",
                "-3.5", "45.5", "0.55",
                "3", "1", "2", "10", "120"
        };
    }


    @Test
    void constructorStoresIdentityFields() {
        assertEquals("G001", game.getGamesID());
        assertEquals(2026, game.getSeason());
        assertEquals(1, game.getWeek());
        assertEquals("REG", game.getSeasonType());
        assertEquals("2026-09-10", game.getGameDate());
    }

    @Test
    void constructorStoresTeamsAndScores() {
        assertEquals("DAL", game.getHomeTeam());
        assertEquals("PHI", game.getAwayTeam());
        assertEquals(24, game.getHomeScore());
        assertEquals(17, game.getAwayScore());
    }

    @Test
    void constructorStoresLines() {
        assertEquals(-3.5, game.getSpreadLine(), DELTA);
        assertEquals(45.5, game.getTotalLine(), DELTA);
        assertEquals(0.55, game.getHomeWinProb(), DELTA);
    }

    @Test
    void constructorStoresStats() {
        assertEquals(3, game.getTouchdowns());
        assertEquals(1, game.getInterceptions());
        assertEquals(2, game.getSacks());
        assertEquals(10, game.getIncompletions());
        assertEquals(120, game.getRushingYards());
    }

    @Test
    void newGameStartsScheduled() {
        assertEquals(GameStatus.SCHEDULED, game.getGameStatus());
    }

    @Test
    void getGameNameFormatsSeasonWeekAndType() {
        assertEquals("2026 Week 1 (REG)", game.getGameName());
    }

    @Test
    void getGameTeamsIsAwayAtHome() {
        assertEquals("PHI @ DAL", game.getGameTeams());
    }

    @Test
    void getFinalScoreIsAwayDashHome() {
        assertEquals("17-24", game.getFinalScore());
    }

    @Test
    void toStringContainsKeyInfo() {
        String s = game.toString();
        assertTrue(s.contains("G001"));
        assertTrue(s.contains("2026 Week 1 (REG)"));
        assertTrue(s.contains("PHI @ DAL"));
        assertTrue(s.contains("2026-09-10"));
        assertTrue(s.contains("SCHEDULED"));
    }

    @Test
    void updateGameStatusToInProgress() {
        game.updateGameStatus(GameStatus.IN_PROGRESS);
        assertEquals(GameStatus.IN_PROGRESS, game.getGameStatus());
    }

    @Test
    void updateGameStatusToCompleted() {
        game.updateGameStatus(GameStatus.COMPLETED);
        assertEquals(GameStatus.COMPLETED, game.getGameStatus());
    }

    @Test
    void updateGameStatusRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> game.updateGameStatus(null));
    }

    @Test
    void winnerUndeterminedWhileScheduled() {
        assertEquals("UNDETERMINED", game.determineWinner());
    }

    @Test
    void winnerUndeterminedWhileInProgress() {
        game.updateGameStatus(GameStatus.IN_PROGRESS);
        assertEquals("UNDETERMINED", game.determineWinner());
    }

    @Test
    void homeTeamWinsWhenHomeScoreHigher() {
        game.updateGameStatus(GameStatus.COMPLETED);
        assertEquals("DAL", game.determineWinner());
    }

    @Test
    void awayTeamWinsWhenAwayScoreHigher() {
        Games g = new Games("G002", 2026, 1, "REG", "2026-09-10",
                "DAL", "PHI", 10, 21,
                -3.5, 45.5, 0.55, 0, 0, 0, 0, 0);
        g.updateGameStatus(GameStatus.COMPLETED);
        assertEquals("PHI", g.determineWinner());
    }

    @Test
    void tieWhenScoresEqual() {
        Games g = new Games("G003", 2026, 1, "REG", "2026-09-10",
                "DAL", "PHI", 17, 17,
                -3.5, 45.5, 0.55, 0, 0, 0, 0, 0);
        g.updateGameStatus(GameStatus.COMPLETED);
        assertEquals("TIE", g.determineWinner());
    }

    @Test
    void fromCsvRowParsesValidRow() {
        Games g = Games.fromCsvRow(validRow());
        assertNotNull(g);
        assertEquals("G001", g.getGamesID());
        assertEquals(2026, g.getSeason());
        assertEquals("DAL", g.getHomeTeam());
        assertEquals("PHI", g.getAwayTeam());
        assertEquals(24, g.getHomeScore());
        assertEquals(-3.5, g.getSpreadLine(), DELTA);
        assertEquals(120, g.getRushingYards());
    }

    @Test
    void fromCsvRowTrimsWhitespace() {
        String[] row = validRow();
        row[0] = "  G001  ";
        row[5] = " DAL ";
        Games g = Games.fromCsvRow(row);
        assertNotNull(g);
        assertEquals("G001", g.getGamesID());
        assertEquals("DAL", g.getHomeTeam());
    }

    @Test
    void fromCsvRowReturnsNullForNullInput() {
        assertNull(Games.fromCsvRow(null));
    }

    @Test
    void fromCsvRowReturnsNullForTooFewColumns() {
        assertNull(Games.fromCsvRow(new String[] {"G001", "2026", "1"}));
    }

    @Test
    void fromCsvRowReturnsNullForBadInteger() {
        String[] row = validRow();
        row[1] = "notAYear";
        assertNull(Games.fromCsvRow(row));
    }

    @Test
    void fromCsvRowReturnsNullForBadDouble() {
        String[] row = validRow();
        row[9] = "abc";
        assertNull(Games.fromCsvRow(row));
    }

    @Test
    void fromCsvRowGameStartsScheduled() {
        assertEquals(GameStatus.SCHEDULED,
                Games.fromCsvRow(validRow()).getGameStatus());
    }

    @Test
    void loadGamesReadsValidRowsAndSkipsHeaderAndBadRows(@TempDir Path dir) throws IOException {
        Path csv = dir.resolve("games.csv");
        Files.writeString(csv,
                "game_id,season,week,season_type,game_date,home_team,away_team,"
                        + "home_score,away_score,spread_line,total_line,home_win_prob,"
                        + "touchdowns,interceptions,sacks,incompletions,rushing_yards\n"
                        + "G001,2026,1,REG,2026-09-10,DAL,PHI,24,17,-3.5,45.5,0.55,3,1,2,10,120\n"
                        + "bad,row\n"
                        + "\n"
                        + "G002,2026,2,REG,2026-09-17,NYG,WAS,10,13,2.5,40.0,0.45,1,0,3,12,90\n");

        ArrayList<Games> loaded = Games.loadGames(csv.toString());

        assertEquals(2, loaded.size());
        assertEquals("G001", loaded.get(0).getGamesID());
        assertEquals("G002", loaded.get(1).getGamesID());
    }

    @Test
    void loadGamesThrowsWhenFileMissing(@TempDir Path dir) {
        String missing = dir.resolve("nope.csv").toString();
        assertThrows(RuntimeException.class, () -> Games.loadGames(missing));
    }

}
