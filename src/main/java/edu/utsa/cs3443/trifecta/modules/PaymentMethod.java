package edu.utsa.cs3443.trifecta.modules;

/**
 * interface method for payment method that is used in payment record
 */
public interface PaymentMethod {
    boolean processPayment(double amount);
}
