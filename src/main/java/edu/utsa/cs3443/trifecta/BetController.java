package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.Bet;
import edu.utsa.cs3443.trifecta.modules.Better;
import edu.utsa.cs3443.trifecta.modules.Games;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.ArrayList;

public class BetController {

    /**
     * Attributes for BetController Class
     */
    private ArrayList<Bet> bets;
    private ArrayList<Better> better;
    private ArrayList<Games> games;

    /**
     * Constructor for BetController Class
     */
    public BetController(ArrayList<Bet> bets, ArrayList<Better> better, ArrayList<Games> games) {
        this.bets = bets;
        this.better = better;
        this.games = games;
    }

    public void loadBetters() {
        // TODO: read betters from your data source (e.g., a CSV file) and add them to betters
    }

    public void loadGames() {
        // TODO: read games from your data source (e.g., a CSV file) and add them to games
    }

    public void addBetter(Better better) {
        better.add(better);
    }

    public void addGames(Games game) {
        games.add(game);
    }

    /**
     * Getters
     */
    public ArrayList<Bet> getBets() {
        return bets;
    }

    public ArrayList<Better> getBetter() {
        return better;
    }

    public ArrayList<Games> getGames() {
        return games;
    }

    public ArrayList<Games> findAvailableGames() {
        ArrayList<Games> available = new ArrayList<>();
        for (Games g : games) {
            // TODO: replace with your real availability check (e.g., g.isAvailable())
            available.add(g);
        }
        return available;
    }

    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}