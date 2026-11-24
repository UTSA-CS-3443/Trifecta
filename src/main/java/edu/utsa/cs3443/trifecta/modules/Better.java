package edu.utsa.cs3443.trifecta.modules;

import java.util.ArrayList;

public class Better extends User {

    /**
     * Attributes for Better Class
     */
    private PaymentMethod paymentMethod;
    private ArrayList<Bet> betHistory;
    private Wallet wallet;
    private ArrayList<CreditCard> cards;


    /**
     * Constructor for Better Class
     */
    public Better(String userID, String userName, String userEmail, String userPassword, String DOB, PaymentMethod paymentMethod) {
        super(userID, userName, userEmail, userPassword, DOB);
        this.betHistory = new ArrayList<>();
        this.cards = new ArrayList<>();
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
     * Saved cards (for deposits/withdrawals, or to pay for bets directly)
     */
    public void addCard(CreditCard card) {
        if (card != null) {
            cards.add(card);
        }
    }

    public void removeCard(CreditCard card) {
        cards.remove(card);
        if (paymentMethod == card) {
            paymentMethod = wallet;   // fall back to the wallet
        }
    }

    /**
     * Stats for the Profile screen
     */
    public int countBets(BetStatus status) {
        int count = 0;
        for (Bet bet : betHistory) {
            if (bet.getBetStatus() == status) count++;
        }
        return count;
    }

    public double getTotalWagered() {
        double total = 0;
        for (Bet bet : betHistory) {
            total += bet.calculateBetsPlaced();
        }
        return total;
    }

    /** Profit or loss on finished bets (pending and refunded bets don't count). */
    public double getNetProfit() {
        double net = 0;
        for (Bet bet : betHistory) {
            if (bet.getBetStatus() == BetStatus.WON) {
                net += bet.calculatePotentialWinnings() - bet.calculateBetsPlaced();
            } else if (bet.getBetStatus() == BetStatus.LOST) {
                net -= bet.calculateBetsPlaced();
            }
        }
        return net;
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

    public ArrayList<CreditCard> getCards() {
        return cards;
    }
}
