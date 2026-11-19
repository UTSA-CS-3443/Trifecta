package edu.utsa.cs3443.trifecta.modules;

import java.time.LocalDateTime;

public class PaymentRecord {
    /**
     * Attributes for PaymentRecord Class
     */
    private String paymentID;
    private double paymentAmount;
    private LocalDateTime paymentDate;
    private boolean paymentSuccessful;
    private PaymentMethod transaction;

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

}
