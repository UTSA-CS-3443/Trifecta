package edu.utsa.cs3443.trifecta.modules;

import java.util.ArrayList;

public class Better extends User {

    /**
     * Attributes for Better Class
     */
    private PaymentMethod paymentMethod;
    private ArrayList<Bet> bets;


    /**
     * Constructor for Better Class
     */
    public Better(String userID, String userName, String userEmail, String userPassword, String DOB, PaymentMethod paymentMethod) {
        //added payment method variable to the super
        super(userID, userName, userEmail, userPassword, DOB, paymentMethod);
        this.paymentMethod = paymentMethod;                     // Better's own field
        this.bets = new ArrayList<>();
    }
}
