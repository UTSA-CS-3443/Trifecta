package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PaymentRecord {
    /**
     * Attributes for PaymentRecord Class
     */
    private String paymentID;
    private double paymentAmount;
    private LocalDateTime paymentDate;
    private boolean paymentSuccessful;
    private PaymentMethod transaction;
    private String description = "";   // e.g. "Deposit", "Bet: PHI to win"

    /**
     * Constructor for PaymentRecord Class
     */
    public PaymentRecord(String paymentID, double paymentAmount, LocalDateTime paymentDate, boolean paymentSuccessful, PaymentMethod transaction) {
        this.paymentID = paymentID;
        this.paymentAmount = paymentAmount;
        this.paymentDate = paymentDate;
        this.paymentSuccessful = paymentSuccessful;
        this.transaction = transaction;
    }

    /**
     * Getters and Setters for PaymentRecord Class
     */
    public String getPaymentID() {
        return paymentID;
    }

    public double getPaymentAmount() {
        return paymentAmount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    public PaymentMethod getTransaction() {
        return transaction;
    }

    public String getDescription() {
        return description;
    }

    public void setPaymentID(String paymentID) {
        this.paymentID = paymentID;
    }

    public void setPaymentAmount(double paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public void setPaymentSuccessful(boolean paymentSuccessful) {
        this.paymentSuccessful = paymentSuccessful;
    }

    public void setTransaction(PaymentMethod transaction) {
        this.transaction = transaction;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * toString (what shows in the Wallet history list)
     */
    @Override
    public String toString() {
        String when = paymentDate.format(DateTimeFormatter.ofPattern("MM/dd h:mm a"));
        String sign = paymentAmount >= 0 ? "+" : "-";
        String via = (transaction instanceof CreditCard) ? "  (" + transaction + ")" : "";
        String failed = paymentSuccessful ? "" : "  DECLINED";
        return String.format("%s   %-34s %s$%.2f%s%s", when, description, sign,
                Math.abs(paymentAmount), via, failed);
    }

}
