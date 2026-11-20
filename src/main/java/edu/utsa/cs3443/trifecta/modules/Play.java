package edu.utsa.cs3443.trifecta.modules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * One play from data/plays.csv (trimmed NFL play-by-play, 2018-2022).
 *
 * CSV columns (16):
 * game_id,play_id,drive,qtr,time,posteam,defteam,down,ydstogo,yrdln,
 * play_type,yards_gained,total_home_score,total_away_score,home_wp,desc
 *
 * game_id matches Games.getGamesID(), e.g. "2018_01_ATL_PHI".
 * The score and home_wp columns describe the moment at the END of the play.
 * home_wp is the home team's chance of winning (0.0 - 1.0).
 */
public class Play {

    /** Path to the play data, relative to the project root. */
    public static final String DEFAULT_PLAYS_FILE = "data/plays.csv";

    private static final int CSV_COLUMNS = 16;

    /**
     * Attributes for Play Class
     */
    private String gameId;
    private int playId;
    private int drive;
    private int quarter;        // 5 = overtime
    private String time;        // clock left in the quarter, e.g. "14:22"
    private String posTeam;     // team with the ball
    private String defTeam;
    private int down;           // 0 = no down (kickoff, extra point, ...)
    private int yardsToGo;
    private String yardLine;    // e.g. "ATL 30" or "MID 50"
    private String playType;    // pass, run, punt, kickoff, field_goal, ...
    private int yardsGained;
    private int homeScore;
    private int awayScore;
    private double homeWinProb; // 0.0 - 1.0, or -1 if unknown
    private String description;

    /**
     * Constructor for Play Class
     */
    public Play(String gameId, int playId, int drive, int quarter, String time,
                String posTeam, String defTeam, int down, int yardsToGo, String yardLine,
                String playType, int yardsGained, int homeScore, int awayScore, double homeWinProb, String description) {
        this.gameId = gameId;
        this.playId = playId;
        this.drive = drive;
        this.quarter = quarter;
        this.time = time;
        this.posTeam = posTeam;
        this.defTeam = defTeam;
        this.down = down;
        this.yardsToGo = yardsToGo;
        this.yardLine = yardLine;
        this.playType = playType;
        this.yardsGained = yardsGained;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.homeWinProb = homeWinProb;
        this.description = description;
    }

    // ---------------------------------------------------------------
    // Loading from CSV
    // ---------------------------------------------------------------

    /**
     * Loads every play of one game from data/plays.csv, in order.
     */
    public static ArrayList<Play> loadPlaysForGame(String gameId) {
        return loadPlaysForGame(DEFAULT_PLAYS_FILE, gameId);
    }

    /**
     * Loads every play of one game from the given file, in order.
     * Plays for a game are stored together, so reading stops once that game is done.
     * Returns an empty list if the game has no plays.
     */
    public static ArrayList<Play> loadPlaysForGame(String filename, String gameId) {
        ArrayList<Play> plays = new ArrayList<>();
        Path path = Paths.get(filename);
        String prefix = gameId + ",";

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine(); // skip header
            boolean inGame = false;
            while ((line = reader.readLine()) != null) {
                // Cheap check first so we only fully parse lines for this game.
                if (!line.startsWith(prefix)) {
                    if (inGame) {
                        break; // finished this game's block
                    }
                    continue;
                }
                inGame = true;
                Play play = fromCsvRow(parseCsvLine(line));
                if (play == null) {
                    System.err.println("Skipping bad play row: " + line);
                } else {
                    plays.add(play);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not read " + path.toAbsolutePath()
                            + " (is plays.csv in the data folder?)", e);
        }
        return plays;
    }

    /**
     * Builds a Play from one parsed CSV row, or returns null if the row is malformed.
     */
    public static Play fromCsvRow(String[] f) {
        if (f == null || f.length < CSV_COLUMNS) {
            return null;
        }
        try {
            return new Play(
                    f[0],                       // game_id
                    parseInt(f[1]),             // play_id
                    parseInt(f[2]),             // drive
                    parseInt(f[3]),             // qtr
                    f[4],                       // time
                    f[5],                       // posteam
                    f[6],                       // defteam
                    parseInt(f[7]),             // down
                    parseInt(f[8]),             // ydstogo
                    f[9],                       // yrdln
                    f[10],                      // play_type
                    parseInt(f[11]),            // yards_gained
                    parseInt(f[12]),            // total_home_score
                    parseInt(f[13]),            // total_away_score
                    f[14].trim().isEmpty() ? -1 : Double.parseDouble(f[14]), // home_wp
                    f[15]);                     // desc
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Empty -> 0; also accepts values like "2.0". */
    private static int parseInt(String s) {
        s = s.trim();
        if (s.isEmpty()) {
            return 0;
        }
        return (int) Double.parseDouble(s);
    }

    /**
     * Splits one CSV line, respecting quotes. Play descriptions contain commas,
     * so they are wrapped in "..." and a literal quote is written as "".
     */
    public static String[] parseCsvLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"'); // escaped quote
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    // ---------------------------------------------------------------
    // Helpers for jumping into a game
    // ---------------------------------------------------------------

    /**
     * Highest drive number in the list (0 if empty).
     */
    public static int countDrives(List<Play> plays) {
        int max = 0;
        for (Play p : plays) {
            max = Math.max(max, p.drive);
        }
        return max;
    }

    /**
     * Index of the first snap (a play with a down) of the given drive.
     * Falls back to the drive's first play (e.g. a kickoff), or -1 if the drive isn't found.
     */
    public static int indexOfDriveStart(List<Play> plays, int drive) {
        int firstOfDrive = -1;
        for (int i = 0; i < plays.size(); i++) {
            Play p = plays.get(i);
            if (p.drive != drive) {
                continue;
            }
            if (firstOfDrive == -1) {
                firstOfDrive = i;
            }
            if (p.down > 0) {
                return i;
            }
        }
        return firstOfDrive;
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public String getGameId() {
        return gameId;
    }

    public int getPlayId() {
        return playId;
    }

    public int getDrive() {
        return drive;
    }

    public int getQuarter() {
        return quarter;
    }

    /** "Q1".."Q4", or "OT". */
    public String getQuarterLabel() {
        return quarter >= 5 ? "OT" : "Q" + quarter;
    }

    public String getTime() {
        return time;
    }

    public String getPosTeam() {
        return posTeam;
    }

    public String getDefTeam() {
        return defTeam;
    }

    public int getDown() {
        return down;
    }

    public int getYardsToGo() {
        return yardsToGo;
    }

    public String getYardLine() {
        return yardLine;
    }

    public String getPlayType() {
        return playType;
    }

    public int getYardsGained() {
        return yardsGained;
    }

    public int getHomeScore() {
        return homeScore;
    }

    public int getAwayScore() {
        return awayScore;
    }

    /** Home team's chance of winning after this play (0.0 - 1.0), or -1 if unknown. */
    public double getHomeWinProb() {
        return homeWinProb;
    }

    public boolean hasWinProb() {
        return homeWinProb >= 0;
    }

    public String getDescription() {
        return description;
    }

    /** e.g. "2nd & 5", or "" if the play has no down. */
    public String getDownAndDistance() {
        if (down < 1 || down > 4) {
            return "";
        }
        String[] names = {"1st", "2nd", "3rd", "4th"};
        return names[down - 1] + " & " + yardsToGo;
    }

    /**
     *toString
     */
    @Override
    public String toString() {
        return gameId + " drive " + drive + " " + getQuarterLabel() + " " + time + " "
                + posTeam + " " + getDownAndDistance() + " at " + yardLine + ": " + description;
    }
}
