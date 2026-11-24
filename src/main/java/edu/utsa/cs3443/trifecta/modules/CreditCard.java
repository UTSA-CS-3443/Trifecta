package edu.utsa.cs3443.trifecta.modules;

public class CreditCard implements PaymentMethod {

    /**
     *Attributes for CreditCard Class
     */
    private String cardHolderName;
    private String lastFourOfCardNumber;
    private String expirationDate;

    /**
     *Constructor for CreditCard Class
     */
    public CreditCard(String cardHolderName, String lastFourOfCardNumber, String expirationDate) {
        this.cardHolderName = cardHolderName;
        this.lastFourOfCardNumber = lastFourOfCardNumber;
        this.expirationDate = expirationDate;
    }

    /**
     * Function to process payment to either better or us
     * @param amount
     * @return
     */
    @Override
    public boolean processPayment(double amount) {
        return amount > 0 && lastFourOfCardNumber != null && lastFourOfCardNumber.matches("\\d{4}");
    }

    /**
     * Getters and Setters for CreditCard Class
     */
    public String getCardHolderName() {
        return cardHolderName;
    }

    public String getCardNumber() {
        return lastFourOfCardNumber;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public void setCardNumber(String cardNumber) {
        this.lastFourOfCardNumber = cardNumber;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    /**
     * toString - what shows in the card lists
     */
    @Override
    public String toString() {
        return "Card ending in " + lastFourOfCardNumber + " (exp " + expirationDate + ")";
    }

}
