package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BetterTest {
    private PaymentMethod paymentMethod;
    private Better better;

    @BeforeEach
    public void setUp() {
        PaymentMethod card = new CreditCard("Test User","4111111111111111", "12/28");
        better = new Better("01", "bobby", "abc@gmail.com", "pass", "12/25/2004", card);
    }

    @Test
    void constructorStoresUserID(){
        assertEquals("01", better.getUserID());
    }

    @Test
    void constructorStoresUserName(){
        assertEquals("bobby", better.getUserName());
    }

    @Test
    void constructorStoresPassword(){
        assertEquals("pass", better.getUserPassword());
    }

    @Test
    void constructorStoresDOB(){
        assertEquals("12/25/2004", better.getDOB());
    }

    @Test
    void constructorStoresEmail(){
        assertEquals("abc@gmail.com", better.getUserEmail());
    }

    @Test
    void setUsernameUpdatesName(){
        better.setUserName("tommy");
        assertEquals("tommy", better.getUserName());
    }

    @Test
    void betterIsAUser() {
        assertInstanceOf(User.class, better);
    }

}
