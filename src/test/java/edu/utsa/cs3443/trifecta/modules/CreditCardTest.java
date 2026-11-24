package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CreditCardTest {
    private CreditCard creditCard;

    @BeforeEach
    void setUp() {
        creditCard = new CreditCard("Test User", "1111", "12/28");
    }

    @Test
    void constructorStoresCardName(){
        assertEquals("Test User", creditCard.getCardHolderName());
    }

    @Test
    void constructorStoresCardNumber(){
        assertEquals("1111", creditCard.getCardNumber());
    }

    @Test
    void constructorStoresExpirationDate(){
        assertEquals("12/28", creditCard.getExpirationDate());
    }

    @Test
    void creditCardIsAPaymentMethod() {
        assertInstanceOf(PaymentMethod.class, creditCard);
    }

    @Test
    void setCardHolderNameUpdatesName() {
        creditCard.setCardHolderName("New Name");
        assertEquals("New Name", creditCard.getCardHolderName());
    }

    @Test
    void setCardNumberUpdatesNumber() {
        creditCard.setCardNumber("2222");
        assertEquals("2222", creditCard.getCardNumber());
    }

    @Test
    void setExpirationDateUpdatesDate() {
        creditCard.setExpirationDate("01/30");
        assertEquals("01/30", creditCard.getExpirationDate());
    }

    @Test
    void processPaymentSucceedsForPositiveAmount() {
        assertTrue(creditCard.processPayment(25.00));
    }

    @Test
    void processPaymentSucceedsForSmallAmount() {
        assertTrue(creditCard.processPayment(0.01));
    }

    @Test
    void processPaymentFailsForZeroAmount() {
        assertFalse(creditCard.processPayment(0));
    }

    @Test
    void processPaymentFailsForNegativeAmount() {
        assertFalse(creditCard.processPayment(-10.00));
    }

    @Test
    void processPaymentFailsWhenCardNumberIsNull() {
        creditCard.setCardNumber(null);
        assertFalse(creditCard.processPayment(25.00));
    }

    @Test
    void processPaymentFailsWhenCardNumberTooShort() {
        creditCard.setCardNumber("123");
        assertFalse(creditCard.processPayment(25.00));
    }

    @Test
    void processPaymentFailsWhenCardNumberTooLong() {
        creditCard.setCardNumber("12345");
        assertFalse(creditCard.processPayment(25.00));
    }

    @Test
    void processPaymentFailsWhenCardNumberHasLetters() {
        creditCard.setCardNumber("12ab");
        assertFalse(creditCard.processPayment(25.00));
    }

    @Test
    void processPaymentFailsWhenFullCardNumberUsed() {
        creditCard.setCardNumber("4111111111111111");
        assertFalse(creditCard.processPayment(25.00));
    }

}
