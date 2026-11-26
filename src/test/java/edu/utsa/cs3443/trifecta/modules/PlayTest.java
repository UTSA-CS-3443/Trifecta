package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlayTest {

    private static final double DELTA = 0.001;

    private Play makePlay(int drive, int down) {
        return new Play("G1", 1, drive, 1, "15:00", "DAL", "PHI",
                down, 10, "DAL 25", "run", 5, 0, 0, 0.55, "test");
    }

    private String[] validRow() {
        return new String[] {
                "G1", "1", "3", "2", "14:22", "DAL", "PHI",
                "2", "5", "DAL 30", "pass", "7", "10", "3", "0.55", "Complete pass"
        };
    }

    @Test
    void constructorStoresFields() {
        Play p = new Play("G1", 7, 3, 2, "14:22", "DAL", "PHI",
                2, 5, "DAL 30", "pass", 7, 10, 3, 0.55, "Complete pass");
        assertEquals("G1", p.getGameId());
        assertEquals(3, p.getDrive());
        assertEquals("DAL", p.getPosTeam());
        assertEquals(10, p.getHomeScore());
        assertEquals(3, p.getAwayScore());
        assertEquals(0.55, p.getHomeWinProb(), DELTA);
    }

    @Test
    void quarterLabelShowsOTForQuarterFive() {
        Play q1 = new Play("G", 1, 1, 1, "", "", "", 1, 10, "", "", 0, 0, 0, 0.5, "");
        Play ot = new Play("G", 1, 1, 5, "", "", "", 1, 10, "", "", 0, 0, 0, 0.5, "");
        assertEquals("Q1", q1.getQuarterLabel());
        assertEquals("OT", ot.getQuarterLabel());
    }

    @Test
    void downAndDistanceFormatsDowns() {
        assertEquals("1st & 10", makePlay(1, 1).getDownAndDistance());
        assertEquals("4th & 10", makePlay(1, 4).getDownAndDistance());
    }

    @Test
    void downAndDistanceEmptyWhenNoDown() {
        assertEquals("", makePlay(1, 0).getDownAndDistance());
    }

    @Test
    void hasWinProbFalseOnlyForUnknownValue() {
        Play unknown = new Play("G", 1, 1, 1, "", "", "", 1, 10, "", "", 0, 0, 0, -1, "");
        assertFalse(unknown.hasWinProb());
        assertTrue(makePlay(1, 1).hasWinProb());
    }

    @Test
    void fromCsvRowParsesValidRow() {
        Play p = Play.fromCsvRow(validRow());
        assertNotNull(p);
        assertEquals(3, p.getDrive());
        assertEquals(2, p.getDown());
        assertEquals(0.55, p.getHomeWinProb(), DELTA);
        assertEquals("Complete pass", p.getDescription());
    }

    @Test
    void fromCsvRowReturnsNullForBadInput() {
        String[] bad = validRow();
        bad[1] = "notANumber";
        assertNull(Play.fromCsvRow(null));
        assertNull(Play.fromCsvRow(new String[] {"G1", "1"}));
        assertNull(Play.fromCsvRow(bad));
    }

    @Test
    void fromCsvRowHandlesEmptyFields() {
        String[] row = validRow();
        row[7] = "";
        row[14] = "";
        Play p = Play.fromCsvRow(row);
        assertEquals(0, p.getDown());
        assertFalse(p.hasWinProb());
    }

    @Test
    void parseCsvLineHandlesQuotedCommas() {
        assertArrayEquals(new String[] {"a", "Smith, J. pass", "c"},
                Play.parseCsvLine("a,\"Smith, J. pass\",c"));
    }

    @Test
    void countDrivesReturnsHighestDrive() {
        List<Play> plays = new ArrayList<>();
        plays.add(makePlay(1, 1));
        plays.add(makePlay(4, 1));
        plays.add(makePlay(2, 1));
        assertEquals(4, Play.countDrives(plays));
    }

    @Test
    void indexOfDriveStartFindsFirstPlayOfDrive() {
        List<Play> plays = new ArrayList<>();
        plays.add(makePlay(1, 1));
        plays.add(makePlay(1, 2));
        plays.add(makePlay(2, 1));
        assertEquals(0, Play.indexOfDriveStart(plays, 1));
        assertEquals(2, Play.indexOfDriveStart(plays, 2));
        assertEquals(-1, Play.indexOfDriveStart(plays, 9));
    }

    @Test
    void indexOfDriveStartSkipsPlaysWithNoDown() {
        List<Play> plays = new ArrayList<>();
        plays.add(makePlay(1, 0));
        plays.add(makePlay(1, 1));
        assertEquals(1, Play.indexOfDriveStart(plays, 1));
    }

    @Test
    void loadPlaysForGameReadsOnlyThatGame(@TempDir Path dir) throws IOException {
        Path csv = dir.resolve("plays.csv");
        Files.writeString(csv,
                "header\n"
                        + "GAME_A,1,1,1,15:00,DAL,PHI,1,10,DAL 25,run,5,0,0,0.55,first\n"
                        + "GAME_A,2,1,1,14:30,DAL,PHI,2,5,DAL 30,pass,5,0,0,0.56,second\n"
                        + "GAME_B,1,1,1,15:00,NYG,WAS,1,10,NYG 25,run,3,0,0,0.50,other\n");

        ArrayList<Play> plays = Play.loadPlaysForGame(csv.toString(), "GAME_A");

        assertEquals(2, plays.size());
        assertEquals("first", plays.get(0).getDescription());
        assertEquals("second", plays.get(1).getDescription());
    }

    @Test
    void loadPlaysForGameThrowsWhenFileMissing(@TempDir Path dir) {
        String missing = dir.resolve("nope.csv").toString();
        assertThrows(java.io.UncheckedIOException.class,
                () -> Play.loadPlaysForGame(missing, "GAME_A"));
    }

}
