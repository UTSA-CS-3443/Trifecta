package edu.utsa.cs3443.trifecta.modules;

public class CreditCard implements PaymentMethod {

    /**
     *Attributes for CreditCard Class
     */
    private String cardHolderName;
    private String cardNumber;
    private String cvc;
    private String expirationDate;

    /**
     *Constructor for CreditCard Class
     */
    public CreditCard(String cardHolderName, String cardNumber, String cvc, String expirationDate) {
        this.cardHolderName = cardHolderName;
        this.cardNumber = cardNumber;
        this.cvc = cvc;
        this.expirationDate = expirationDate;
    }

    @Override
    public boolean processPayment(double amount) {
        return false;
    }

    /**
     * Getters and Setters for CreditCard Class
     */
    public String getCardHolderName() {
        return cardHolderName;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getCvc() {
        return cvc;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public void setCvc(String cvc) {
        this.cvc = cvc;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

}
