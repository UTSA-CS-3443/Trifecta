package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {
    private static final double DELTA = 0.001;

    private Better owner;
    private Wallet wallet;

    @BeforeEach
    public void setUp() {
        PaymentMethod paymentMethod = new CreditCard("Test User", "1111", "12/28");
        owner = new Better("01", "Test User", "abc@gmail.com", "password", "12/25/2004", paymentMethod);
        wallet = new Wallet("W001", 100.00, owner);
    }

    @Test
    void constructorStoresWalletID(){
        assertEquals("W001", wallet.getWalletID());
    }

    @Test
    void constructorStoresOwner(){
        assertEquals(owner, wallet.getOwner());
    }

    @Test
    void constructorStoresPaymentMethod(){
        assertInstanceOf(PaymentMethod.class, wallet);
    }

    @Test
    void constructorStoresBalance(){
        assertEquals(100.00, wallet.getBalance());
    }

    @Test
    void depositIncreaseBalance(){
        assertTrue(wallet.deposit(50.00));
        assertEquals(150.00, wallet.getBalance(), DELTA);
    }

    @Test
    void depositSmallAmountWorks(){
        assertTrue(wallet.deposit(0.01));
        assertEquals(100.01,wallet.getBalance(), DELTA);
    }

    @Test
    void depositZeroIsRejected() {
        assertFalse(wallet.deposit(0));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void depositNegativeIsRejected() {
        assertFalse(wallet.deposit(-25.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void multipleDepositsAccumulate() {
        wallet.deposit(10.00);
        wallet.deposit(20.00);
        wallet.deposit(30.00);
        assertEquals(160.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawDecreasesBalance() {
        assertTrue(wallet.withdraw(40.00));
        assertEquals(60.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawEntireBalanceWorks() {
        assertTrue(wallet.withdraw(100.00));
        assertEquals(0.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawMoreThanBalanceIsRejected() {
        assertFalse(wallet.withdraw(100.01));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawZeroIsRejected() {
        assertFalse(wallet.withdraw(0));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawNegativeIsRejected() {
        assertFalse(wallet.withdraw(-10.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void withdrawFromEmptyWalletIsRejected() {
        Wallet empty = new Wallet("W002", 0.00, owner);
        assertFalse(empty.withdraw(1.00));
        assertEquals(0.00, empty.getBalance(), DELTA);
    }

    @Test
    void secondWithdrawFailsWhenFundsRunOut() {
        assertTrue(wallet.withdraw(70.00));
        assertFalse(wallet.withdraw(70.00));
        assertEquals(30.00, wallet.getBalance(), DELTA);
    }

    @Test
    void sufficientFundsWhenAmountBelowBalance() {
        assertTrue(wallet.hasSufficientFunds(50.00));
    }

    @Test
    void sufficientFundsWhenAmountEqualsBalance() {
        assertTrue(wallet.hasSufficientFunds(100.00));
    }

    @Test
    void insufficientFundsWhenAmountAboveBalance() {
        assertFalse(wallet.hasSufficientFunds(100.01));
    }

    @Test
    void negativeAmountIsNeverSufficient() {
        assertFalse(wallet.hasSufficientFunds(-1.00));
    }

    @Test
    void zeroAmountCountsAsSufficient() {
        assertTrue(wallet.hasSufficientFunds(0));
    }

    @Test
    void hasSufficientFundsDoesNotChangeBalance() {
        wallet.hasSufficientFunds(50.00);
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void deductBetAmountReducesBalance() {
        assertTrue(wallet.deductBetAmount(25.00));
        assertEquals(75.00, wallet.getBalance(), DELTA);
    }

    @Test
    void deductBetAmountRejectedWhenInsufficient() {
        assertFalse(wallet.deductBetAmount(500.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void deductBetAmountRejectedForNonPositive() {
        assertFalse(wallet.deductBetAmount(0));
        assertFalse(wallet.deductBetAmount(-5.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void processPaymentSucceedsAndDeducts() {
        assertTrue(wallet.processPayment(30.00));
        assertEquals(70.00, wallet.getBalance(), DELTA);
    }

    @Test
    void processPaymentFailsWhenInsufficient() {
        assertFalse(wallet.processPayment(200.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void processPaymentFailsForNonPositiveAmount() {
        assertFalse(wallet.processPayment(0));
        assertFalse(wallet.processPayment(-10.00));
        assertEquals(100.00, wallet.getBalance(), DELTA);
    }

    @Test
    void processPaymentWorksThroughPaymentMethodReference() {
        PaymentMethod method = wallet;
        assertTrue(method.processPayment(10.00));
        assertEquals(90.00, wallet.getBalance(), DELTA);
    }

    @Test
    void depositThenWithdrawFlow() {
        wallet.deposit(50.00);
        assertTrue(wallet.withdraw(120.00));
        assertEquals(30.00, wallet.getBalance(), DELTA);
    }

    @Test
    void depositMakesPreviouslyUnaffordableBetPossible() {
        assertFalse(wallet.deductBetAmount(150.00));
        wallet.deposit(100.00);
        assertTrue(wallet.deductBetAmount(150.00));
        assertEquals(50.00, wallet.getBalance(), DELTA);
    }

}
