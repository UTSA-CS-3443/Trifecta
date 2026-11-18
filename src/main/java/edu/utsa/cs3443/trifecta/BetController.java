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

    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}