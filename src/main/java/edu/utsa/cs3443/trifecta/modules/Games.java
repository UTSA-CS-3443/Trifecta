package edu.utsa.cs3443.trifecta.modules;

public class Games {
    /**
     * Enumeration GameStatus
     */
    enum GameStatus {
        SCHEDULED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    /**
     * Attributes for the Games Class
     */
    private String gamesID;
    private String gameName;
    private String gameDate;
    private String gameTeams;
    private int touchdowns;
    private String players;
    private boolean playerStatus;
    private GameStatus gameStatus;


    /**
     * Constructor for Games class
     */
    public Games(String gamesID, String gameName, String gameDate, String gameTeams, int touchdowns, String players) {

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

    public int getTouchdowns() {
        return touchdowns;
    }

    public String getPlayers() {
        return players;
    }

    public boolean isPlayerStatus() {
        return playerStatus;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public void setGamesID(String gamesID) {
        this.gamesID = gamesID;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public void setGameDate(String gameDate) {
        this.gameDate = gameDate;
    }

    public void setGameTeams(String gameTeams) {
        this.gameTeams = gameTeams;
    }

    public void setTouchdowns(int touchdowns) {
        this.touchdowns = touchdowns;
    }

    public void setPlayers(String players) {
        this.players = players;
    }

    public void setPlayerStatus(boolean playerStatus) {
        this.playerStatus = playerStatus;
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }


    /**
     *toString
     */

    @Override
    public String toString() {
        return "Games{" +
                "gamesID='" + gamesID + '\'' +
                ", gameName='" + gameName + '\'' +
                ", gameDate='" + gameDate + '\'' +
                ", gameTeams='" + gameTeams + '\'' +
                ", touchdowns=" + touchdowns +
                ", players='" + players + '\'' +
                ", playerStatus=" + playerStatus +
                ", gameStatus=" + gameStatus +
                '}';
    }
}
