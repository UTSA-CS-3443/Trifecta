package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDate;

/**
 * One NFL game from the 2018-2022 data (one row of data/games.csv).
 *
 * All games in the data are finished, so every value here is final.
 * Lines and stats come from the nflverse play-by-play data:
 *  - spreadLine is the expected HOME margin of victory
 *    (positive = home team favored, e.g. 7.5 means home favored by 7.5).
 *  - totalLine is the over/under on total points.
 *  - the stat fields are totals for the whole game (both teams combined).
 */
public class Game {

    private final String gameId;
    private final int season;
    private final int week;
    private final boolean playoff;
    private final LocalDate gameDate;
    private final String homeTeam;
    private final String awayTeam;
    private final int homeScore;
    private final int awayScore;
    private final double spreadLine;
    private final double totalLine;
    private final double homeWinProbability;
    private final int touchdowns;
    private final int interceptions;
    private final int sacks;
    private final int incompletions;
    private final int rushingYards;

    public Game(String gameId, int season, int week, boolean playoff, LocalDate gameDate,
                String homeTeam, String awayTeam, int homeScore, int awayScore,
                double spreadLine, double totalLine, double homeWinProbability,
                int touchdowns, int interceptions, int sacks, int incompletions, int rushingYards) {
        this.gameId = gameId;
        this.season = season;
        this.week = week;
        this.playoff = playoff;
        this.gameDate = gameDate;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
        this.spreadLine = spreadLine;
        this.totalLine = totalLine;
        this.homeWinProbability = homeWinProbability;
        this.touchdowns = touchdowns;
        this.interceptions = interceptions;
        this.sacks = sacks;
        this.incompletions = incompletions;
        this.rushingYards = rushingYards;
    }

    /** Home score minus away score (negative = away team won, 0 = tie). */
    public int getHomeMargin() {
        return homeScore - awayScore;
    }

    public int getTotalPoints() {
        return homeScore + awayScore;
    }

    /** e.g. "ATL @ PHI" */
    public String getMatchup() {
        return awayTeam + " @ " + homeTeam;
    }

    public String getGameId() { return gameId; }
    public int getSeason() { return season; }
    public int getWeek() { return week; }
    public boolean isPlayoff() { return playoff; }
    public LocalDate getGameDate() { return gameDate; }
    public String getHomeTeam() { return homeTeam; }
    public String getAwayTeam() { return awayTeam; }
    public int getHomeScore() { return homeScore; }
    public int getAwayScore() { return awayScore; }
    public double getSpreadLine() { return spreadLine; }
    public double getTotalLine() { return totalLine; }
    /** Vegas-implied chance (0-1) the home team wins, at kickoff. Useful for making moneyline odds. */
    public double getHomeWinProbability() { return homeWinProbability; }
    public int getTouchdowns() { return touchdowns; }
    public int getInterceptions() { return interceptions; }
    public int getSacks() { return sacks; }
    public int getIncompletions() { return incompletions; }
    public int getRushingYards() { return rushingYards; }

    @Override
    public String toString() {
        return season + " Week " + week + ": " + getMatchup()
                + " (" + awayScore + "-" + homeScore + ")";
    }
}