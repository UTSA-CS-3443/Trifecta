package edu.utsa.cs3443.trifecta.modules;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * One NFL game, loaded from data/gamefile.csv.
 *
 * CSV columns (17):
 * game_id,season,week,season_type,game_date,home_team,away_team,home_score,away_score,
 * spread_line,total_line,home_win_prob,touchdowns,interceptions,sacks,incompletions,rushing_yards
 */
public class Games {

    /** Path to the game data, relative to the project root (IntelliJ's working directory). */
    public static final String DEFAULT_GAMES_FILE = "data/gamefile.csv";

    private static final int CSV_COLUMNS = 17;

    /**
     * Attributes for the Games Class
     */
    private String gamesID;
    private int season;
    private int week;
    private String seasonType;   // REG or POST
    private String gameDate;
    private String homeTeam;
    private String awayTeam;
    private int homeScore;
    private int awayScore;
    private double spreadLine;
    private double totalLine;
    private double homeWinProb;
    private int touchdowns;
    private int interceptions;
    private int sacks;
    private int incompletions;
    private int rushingYards;
    private GameStatus gameStatus;

    /**
     * Constructor for Games class
     */
    public Games(String gamesID, int season, int week, String seasonType, String gameDate,
                 String homeTeam, String awayTeam, int homeScore, int awayScore,
                 double spreadLine, double totalLine, double homeWinProb,
                 int touchdowns, int interceptions, int sacks, int incompletions, int rushingYards) {
        this.gamesID = gamesID;
        this.season = season;
        this.week = week;
        this.seasonType = seasonType;
        this.gameDate = gameDate;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.spreadLine = spreadLine;
        this.totalLine = totalLine;
        this.homeWinProb = homeWinProb;
        this.touchdowns = touchdowns;
        this.interceptions = interceptions;
        this.sacks = sacks;
        this.incompletions = incompletions;
        this.rushingYards = rushingYards;
        // Games start open for betting; set to COMPLETED to "play" them and settle bets.
        this.gameStatus = GameStatus.SCHEDULED;
    }

    // ---------------------------------------------------------------
    // Loading from CSV
    // ---------------------------------------------------------------

    /** Shared list so status changes (IN_PROGRESS, COMPLETED) survive switching screens. */
    private static ArrayList<Games> allGames;

    /**
     * Returns every game, loading data/gamefile.csv the first time only.
     */
    public static ArrayList<Games> getAllGames() {
        if (allGames == null) {
            allGames = loadGames();
        }
        return allGames;
    }

    /**
     * Loads every game from data/gamefile.csv.
     */
    public static ArrayList<Games> loadGames() {
        return loadGames(DEFAULT_GAMES_FILE);
    }

    /**
     * Loads every game from the given CSV file. Bad rows are skipped with a message.
     */
    public static ArrayList<Games> loadGames(String filename) {
        ArrayList<Games> games = new ArrayList<>();
        Path path = Paths.get(filename);

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine(); // skip header
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                Games game = fromCsvRow(line.split(",", -1));
                if (game == null) {
                    System.err.println("Skipping bad game row " + lineNumber + ": " + line);
                } else {
                    games.add(game);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Could not read " + path.toAbsolutePath()
                            + " (is the data folder in the project root?)", e);
        }
        return games;
    }

    /**
     * Builds a Games object from one CSV row, or returns null if the row is malformed.
     */
    public static Games fromCsvRow(String[] f) {
        if (f == null || f.length < CSV_COLUMNS) {
            return null;
        }
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].trim();
        }
        try {
            return new Games(
                    f[0],                          // game_id
                    Integer.parseInt(f[1]),        // season
                    Integer.parseInt(f[2]),        // week
                    f[3],                          // season_type
                    f[4],                          // game_date
                    f[5],                          // home_team
                    f[6],                          // away_team
                    Integer.parseInt(f[7]),        // home_score
                    Integer.parseInt(f[8]),        // away_score
                    Double.parseDouble(f[9]),      // spread_line
                    Double.parseDouble(f[10]),     // total_line
                    Double.parseDouble(f[11]),     // home_win_prob
                    Integer.parseInt(f[12]),       // touchdowns
                    Integer.parseInt(f[13]),       // interceptions
                    Integer.parseInt(f[14]),       // sacks
                    Integer.parseInt(f[15]),       // incompletions
                    Integer.parseInt(f[16]));      // rushing_yards
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public String getGamesID() {
        return gamesID;
    }

    /** e.g. "2018 Week 1 (REG)" */
    public String getGameName() {
        return season + " Week " + week + " (" + seasonType + ")";
    }

    public String getGameDate() {
        return gameDate;
    }

    /** e.g. "ATL @ PHI" (away @ home) */
    public String getGameTeams() {
        return awayTeam + " @ " + homeTeam;
    }

    public int getSeason() {
        return season;
    }

    public int getWeek() {
        return week;
    }

    public String getSeasonType() {
        return seasonType;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public int getHomeScore() {
        return homeScore;
    }

    public int getAwayScore() {
        return awayScore;
    }

    /** Final score as "away-home", e.g. "12-18". */
    public String getFinalScore() {
        return awayScore + "-" + homeScore;
    }

    public double getSpreadLine() {
        return spreadLine;
    }

    public double getTotalLine() {
        return totalLine;
    }

    public double getHomeWinProb() {
        return homeWinProb;
    }

    public int getTouchdowns() {
        return touchdowns;
    }

    public int getInterceptions() {
        return interceptions;
    }

    public int getSacks() {
        return sacks;
    }

    public int getIncompletions() {
        return incompletions;
    }

    public int getRushingYards() {
        return rushingYards;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    /**
     * Function to update game status
     * @param gameStatus
     */
    public void updateGameStatus(GameStatus gameStatus) {
        if (gameStatus == null) {
            throw new IllegalArgumentException("Game status cannot be null");
        }
        this.gameStatus = gameStatus;
    }

    /**
     * Returns the winning team's abbreviation (e.g. "PHI"), "TIE", or "UNDETERMINED"
     * if the game hasn't been completed yet.
     */
    public String determineWinner() {
        if (gameStatus != GameStatus.COMPLETED) {
            return "UNDETERMINED";
        }
        if (homeScore > awayScore) {
            return homeTeam;
        }
        if (awayScore > homeScore) {
            return awayTeam;
        }
        return "TIE";
    }

    /**
     *toString
     */
    @Override
    public String toString() {
        return gamesID + " - " + getGameName() + ": " + getGameTeams()
                + " (" + gameDate + ", " + gameStatus + ")";
    }
}
