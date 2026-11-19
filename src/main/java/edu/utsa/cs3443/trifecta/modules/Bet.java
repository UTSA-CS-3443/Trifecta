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

    public void updateStatus(BetStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Bet status cannot be null.");
        }
        this.betStatus = status;
    }

    public void updateBetsPlaced(String betsPlaced) {
        checkStake(betsPlaced);
        this.betPlaced = betsPlaced;
    }

    public void updateBetOdds(String betOdds) {
        checkOdds(betOdds);
        this.betOdds = betOdds;
    }

    public double calculateBetsPlaced() {
        return parse(betPlaced, "Bet amount");
    }

    public void retrievePaymentRecord(PaymentRecord paymentRecord) {
        this.paymentRecord = paymentRecord;
    }

    public double calculatePotentialWinnings() {
        return calculateBetsPlaced() * parse(betOdds, "Bet odds");
    }

    public void placeBet() {
        this.dateAndTime = LocalDateTime.now();
        this.betStatus = BetStatus.PENDING;
    }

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

    private static void checkStake(String value) {
        if (parse(value, "Bet amount") < 0) {
            throw new IllegalArgumentException("Bet amount cannot be negative.");
        }
    }

    private static void checkOdds(String value) {
        if (parse(value, "Bet odds") <= 0) {
            throw new IllegalArgumentException("Bet odds must be greater than zero.");
        }
    }

    @Override
    public String toString() {
        return betID + " [" + betStatus + "] stake=" + betPlaced + " odds=" + betOdds + " pick=" + selection;
    }

}
