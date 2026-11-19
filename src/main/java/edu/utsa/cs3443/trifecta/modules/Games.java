package edu.utsa.cs3443.trifecta.modules;

public class Games {

    /**
     * Attributes for the Games Class
     */
    private String gamesID;
    private String gameName;
    private String gameDate;
    private String gameTeams;
    private String touchdowns;
    private String players;
    private String playerStatus;
    private GameStatus gameStatus;


    /**
     * Constructor for Games class
     */
    public Games(String gamesID, String gameName, String gameDate, String gameTeams, String touchdowns, String players, String playerStatus) {
        this.gamesID = gamesID;
        this.gameName = gameName;
        this.gameDate = gameDate;
        this.gameTeams = gameTeams;
        this.touchdowns = touchdowns;
        this.players = players;
        this.playerStatus = playerStatus;
        this.gameStatus = GameStatus.SCHEDULED;
    }

    /**
     * Getters and Setters for Games class
     */
    public String getGamesID() {
        return gamesID;
    }

    public String getGameName() {
        return gameName;
    }

    public String getGameDate() {
        return gameDate;
    }

    public String getGameTeams() {
        return gameTeams;
    }

    public String getTouchdowns() {
        return touchdowns;
    }

    public String getPlayers() {
        return players;
    }

    public String getPlayerStatus() {
        return playerStatus;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public void setTouchdowns(String touchdowns) {
        this.touchdowns = touchdowns;
    }

    public void updateGameStatus(GameStatus gameStatus) {
        if (gameStatus == null) {
            throw new IllegalArgumentException("Game status cannot be null");
        }
        this.gameStatus = gameStatus;
    }

    public String determineWinner() {
        if (gameStatus != GameStatus.COMPLETED || gameTeams == null || touchdowns == null) {
            return "UNDETERMINED";
        }
        String[] teams = gameTeams.split("(?i)\\s+vs\\.?\\s+");
        String[] scores = touchdowns.split("-");
        if (teams.length != 2 || scores.length != 2) {
            return "UNDETERMINED";
        }
        try {
            int first = Integer.parseInt(scores[0].trim());
            int second = Integer.parseInt(scores[1].trim());
            if (first > second) {
                return teams[0].trim();
            }
            if (first < second) {
                return teams[1].trim();
            }
            return "TIE";
        }catch (NumberFormatException e) {
            return "UNDETERMINED";
        }
    }

    /**
     *toString
     */

    @Override
    public String toString() {
        return gamesID + " - " + gameName + " (" + gameTeams + ", " + gameDate + ", " + gameStatus + ")";
    }
}
