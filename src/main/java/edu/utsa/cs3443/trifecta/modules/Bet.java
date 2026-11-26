package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;


public class Bet {

    /**
     * Attributes for the Bet Class
     */
    private String betID;
    private String betPlaced;
    private String betOdds;
    private Better better;
    private Games games;
    private BetStatus betStatus;
    private PaymentRecord paymentRecord;
    private LocalDateTime dateAndTime;
    private String selection;

    /**
     * Constructor for Bet Class
     */
    public Bet(String betID, String betsPlaced, String betOdds) {
        checkStake(betsPlaced);
        checkOdds(betOdds);
        this.betID = betID;
        this.betPlaced = betsPlaced;
        this.betOdds = betOdds;
        this.betStatus = BetStatus.PENDING;
    }

    /**
     * Function that updates the status of games going on
     * @param status
     */
    public void updateStatus(BetStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Bet status cannot be null.");
        }
        if (this.betStatus != BetStatus.PENDING) {
            throw new IllegalStateException("Bet already settled");
        }
        this.betStatus = status;
    }

    /**
     * Function that updates when bets are place on a game
     * @param betsPlaced
     */
    public void updateBetsPlaced(String betsPlaced) {
        checkStake(betsPlaced);
        this.betPlaced = betsPlaced;
    }

    /**
     * Function that updates and changes betting odds
     * @param betOdds
     */
    public void updateBetOdds(String betOdds) {
        checkOdds(betOdds);
        this.betOdds = betOdds;
    }

    /**
     * A function that calculates the bet amounts that are placed
     * @return
     */
    public double calculateBetsPlaced() {
        return parse(betPlaced, "Bet amount");
    }

    /**
     * A function that retrieves the payment records of an individual
     * @param paymentRecord
     */
    public void retrievePaymentRecord(PaymentRecord paymentRecord) {
        this.paymentRecord = paymentRecord;
    }

    /**
     * Function that calculates the potional winnings an individual can receive
     * @return
     */
    public double calculatePotentialWinnings() {
        return calculateBetsPlaced() * parse(betOdds, "Bet odds");
    }

    /**
     * Function that stores users bets placed with date and time as well as bet status
     */
    public void placeBet() {
        this.dateAndTime = LocalDateTime.now();
        this.betStatus = BetStatus.PENDING;
    }


    /**
     * Getters and Setters
     * @return
     */
    public String getBetID() { return betID; }
    public String getBetPlaced() { return betPlaced; }
    public String getBetOdds() { return betOdds; }
    public Better getBetter() { return better; }
    public Games getGames() { return games; }
    public BetStatus getBetStatus() { return betStatus; }
    public PaymentRecord getPaymentRecord() { return paymentRecord; }
    public LocalDateTime getDateAndTime() { return dateAndTime; }
    public String getSelection() { return selection; }
    public void setBetter(Better better) { this.better = better; }
    public void setGames(Games games) { this.games = games; }
    public void setSelection(String selection) { this.selection = selection; }

    /**
     * A parse function used to remove any unnecessary info form users bets
     * @param value
     * @param label
     * @return
     */
    private static double parse(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        try {
            return Double.parseDouble(value.replace("$", "").replace(",", "").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " is not a number: " + value);
        }
    }

    /**
     * Checks to see if bets are correct or not
     * @param value
     */
    private static void checkStake(String value) {
        if (parse(value, "Bet amount") < 0) {
            throw new IllegalArgumentException("Bet amount cannot be negative.");
        }
    }

    /**
     * Function used to check whether betting odds are correct or not
     * @param value
     */
    private static void checkOdds(String value) {
        if (parse(value, "Bet odds") <= 0) {
            throw new IllegalArgumentException("Bet odds must be greater than zero.");
        }
    }

    /**
     * ToString function
     * @return
     */
    @Override
    public String toString() {
        return betID + " [" + betStatus + "] stake=" + betPlaced + " odds=" + betOdds + " pick=" + selection;
    }

}
