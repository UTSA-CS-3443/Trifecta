package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;

public class Bet {
    /**
     * Enumeration for bets
     */
    enum BetStatus {
        PENDING,
        WON,
        LOST,
        CANCELLED
    }

    /**
     * Attributes for the Bet Class
     */
    private String betID;
    private String betPlaced;
    private String betOdds;
    private Better better;
    private Games games;
    private PaymentRecord paymentRecord;
    private LocalDateTime dateTime;
    private BetStatus betStatus;

    /**
     * Constructor for Bet Class
     */
    public Bet(String betID, String betPlaced, String betOdds){
        this.betID = betID;
        this.betPlaced = betPlaced;
        this.betOdds = betOdds;
        this.better = better;
        this.games = games;
        this.paymentRecord = paymentRecord;
        this.dateTime = LocalDateTime.now();   // the bet is placed when it's created
        this.betStatus = BetStatus.PENDING;    // every new bet starts as pending
    }

}
