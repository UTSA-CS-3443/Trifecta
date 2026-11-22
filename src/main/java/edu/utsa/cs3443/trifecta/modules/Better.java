package edu.utsa.cs3443.trifecta.modules;

import java.util.ArrayList;

public class Better extends User {

    /**
     * Attributes for Better Class
     */
    private PaymentMethod paymentMethod;
    private ArrayList<Bet> betHistory;
    private Wallet wallet;


    /**
     * Constructor for Better Class
     */
    public Better(String userID, String userName, String userEmail, String userPassword, String DOB, PaymentMethod paymentMethod) {
        super(userID, userName, userEmail, userPassword, DOB);
        this.betHistory = new ArrayList<>();
        this.wallet = new Wallet(userID, 0.0, this);
        this.paymentMethod = (paymentMethod == null) ? this.wallet : paymentMethod;
    }

    /**
     * Function to allow betters to cancelBets depending on what the game status is
     * @param bet
     * @return
     */
    public boolean cancelBet(Bet bet) {
        if (bet == null || !betHistory.contains(bet)) {
            return false;
        }
        if (bet.getBetStatus() != BetStatus.PENDING) {
            return false;
        }
        if (bet.getGames() != null && bet.getGames().getGameStatus() != GameStatus.SCHEDULED) {
            return false;
        }
        bet.updateStatus(BetStatus.CANCELLED);
        wallet.deposit(bet.calculateBetsPlaced());
        return true;
    }

    /**
     * Function to add bets to betters history to keep track of info and send it to better
     * @param bet
     */
    public void addBetToHistory(Bet bet) {
        if (bet != null && !betHistory.contains(bet)) {
            betHistory.add(bet);
        }
    }

    /**
     * Function to update payment history. Also, checks if history is null and throws exception
     * @param paymentMethod
     */
    public void updatePaymentHistory(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException("PaymentRecord cannot be null");
        }
        this.paymentMethod = paymentMethod;
    }

    /**
     * Getters
     * @return
     */
    public ArrayList<Bet> getBetHistory() {
        return betHistory;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public Wallet getWallet() {
        return wallet;
    }
}
