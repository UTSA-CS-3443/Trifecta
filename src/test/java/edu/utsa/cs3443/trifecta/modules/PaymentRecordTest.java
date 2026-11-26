package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentRecordTest {

    private static final double DELTA = 0.001;

    private PaymentMethod card;
    private LocalDateTime date;
    private PaymentRecord record;

    @BeforeEach
    void setUp() {
        card = new CreditCard("Test User", "1111", "12/28");
        date = LocalDateTime.of(2026, 11, 24, 14, 30);
        record = new PaymentRecord("P001", 25.50, date, true, card);
    }

    @Test
    void constructorStoresPaymentID() {
        assertEquals("P001", record.getPaymentID());
    }

    @Test
    void constructorStoresPaymentAmount() {
        assertEquals(25.50, record.getPaymentAmount(), DELTA);
    }

    @Test
    void constructorStoresPaymentDate() {
        assertEquals(date, record.getPaymentDate());
    }

    @Test
    void constructorStoresSuccessFlag() {
        assertTrue(record.isPaymentSuccessful());
    }

    @Test
    void constructorStoresTransactionMethod() {
        assertSame(card, record.getTransaction());
    }

    @Test
    void failedPaymentIsStoredAsFailed() {
        PaymentRecord failed = new PaymentRecord("P002", 10.00, date, false, card);
        assertFalse(failed.isPaymentSuccessful());
    }

    @Test
    void setPaymentIDUpdatesID() {
        record.setPaymentID("P999");
        assertEquals("P999", record.getPaymentID());
    }

    @Test
    void setPaymentAmountUpdatesAmount() {
        record.setPaymentAmount(100.00);
        assertEquals(100.00, record.getPaymentAmount(), DELTA);
    }

    @Test
    void setPaymentDateUpdatesDate() {
        LocalDateTime newDate = LocalDateTime.of(2027, 1, 5, 9, 0);
        record.setPaymentDate(newDate);
        assertEquals(newDate, record.getPaymentDate());
    }

    @Test
    void setPaymentSuccessfulUpdatesFlag() {
        record.setPaymentSuccessful(false);
        assertFalse(record.isPaymentSuccessful());
        record.setPaymentSuccessful(true);
        assertTrue(record.isPaymentSuccessful());
    }

    @Test
    void setTransactionReplacesPaymentMethod() {
        PaymentMethod other = new CreditCard("Other User", "2222", "01/30");
        record.setTransaction(other);
        assertSame(other, record.getTransaction());
    }

    @Test
    void settersDoNotAffectOtherFields() {
        record.setPaymentAmount(5.00);
        assertEquals("P001", record.getPaymentID());
        assertEquals(date, record.getPaymentDate());
        assertTrue(record.isPaymentSuccessful());
        assertSame(card, record.getTransaction());
    }

    @Test
    void zeroAmountIsAllowed() {
        record.setPaymentAmount(0);
        assertEquals(0.0, record.getPaymentAmount(), DELTA);
    }

    @Test
    void negativeAmountIsCurrentlyAccepted() {
        record.setPaymentAmount(-5.00);
        assertEquals(-5.00, record.getPaymentAmount(), DELTA);
    }

    @Test
    void storedTransactionCanProcessThePaymentAmount() {
        assertTrue(record.getTransaction().processPayment(record.getPaymentAmount()));
    }

}
