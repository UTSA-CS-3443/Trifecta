package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Wallet implements PaymentMethod {

    /**
     * Attributes for Wallet Class
     */
    private String walletID;
    private double balance;
    private Better owner;
    private ArrayList<PaymentRecord> history = new ArrayList<>();   // newest first
    private int nextRecordNumber = 1;

    /**
     * Constructor for Wallet Class
     */
    public  Wallet(String walletID, double balance, Better owner) {
        this.walletID = walletID;
        this.balance = balance;
        this.owner = owner;
    }

    /**
     * Function used to allow betters to deposit money into there wallets
     * @param amount
     * @return
     */
    public boolean deposit(double amount) {
        if(amount <= 0) {
            return false;
        }
        balance = balance + amount;
        return true;
    }

    /**
     * Function that allows betters to withdraw there money when need be
     * @param amount
     * @return
     */
    public boolean withdraw(double amount) {
        if(amount <= 0 || !hasSufficientFunds(amount)) {
            return false;
        }
        balance = balance - amount;
        return true;
    }

    /**
     * Adds an entry to the transaction history shown on the Wallet screen.
     * amount is positive for money in, negative for money out.
     */
    public PaymentRecord log(String description, double amount, PaymentMethod method, boolean successful) {
        PaymentRecord record = new PaymentRecord(walletID + "-" + nextRecordNumber++, amount,
                LocalDateTime.now(), successful, method);
        record.setDescription(description);
        history.add(0, record);
        return record;
    }

    /**
     * Getters and setters
     * @param amount
     * @return
     */
    public boolean hasSufficientFunds(double amount) {
        return amount >= 0 && balance >= amount;
    }

    public boolean deductBetAmount(double amount) {
        return withdraw(amount);
    }

    public String getWalletID() {
        return walletID;
    }

    public double getBalance() {
        return balance;
    }

    public Better getOwner() {
        return owner;
    }

    public ArrayList<PaymentRecord> getHistory() {
        return history;
    }

    /**
     * Function used to process the payment from better
     * @param amount
     * @return
     */
    @Override
    public boolean processPayment(double amount){
        return deductBetAmount(amount);
    }

    @Override
    public String toString() {
        return String.format("Trifecta Wallet ($%.2f)", balance);
    }

}
