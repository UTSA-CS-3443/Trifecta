package edu.utsa.cs3443.trifecta.modules;

public class Wallet implements PaymentMethod {

    /**
     * Attributes for Wallet Class
     */
    private String walletID;
    private double balance;
    private Better owner;

    /**
     * Constructor for Wallet Class
     */
    public  Wallet(String walletID, double balance, Better owner) {
        this.walletID = walletID;
        this.balance = balance;
        this.owner = owner;
    }

    public boolean deposit(double amount) {
        if(amount <= 0) {
            return false;
        }
        balance = balance + amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if(amount <= 0 || !hasSufficientFunds(amount)) {
            return false;
        }
        balance = balance - amount;
        return true;
    }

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

    @Override
    public boolean processPayment(double amount){
        return deductBetAmount(amount);
    }

}
