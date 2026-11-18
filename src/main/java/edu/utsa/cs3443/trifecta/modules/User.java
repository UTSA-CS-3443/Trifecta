package edu.utsa.cs3443.trifecta.modules;

public class User {
    /**
     * Attributes for the User Class
     */
    private String userID;
    private String userName;
    private String userEmail;
    private String userPassword;
    private String DOB;

    /**
     * Constructor for User Class
     */
    public User(String userID, String userName, String userEmail, String userPassword, String DOB) {
        //filled constructor with variables to be mapped to
        this.userID = userID;
        this.userName = userName;
        this.userEmail = userEmail;
        this.userPassword = userPassword;
        this.DOB = DOB;
    }

    /**
     * Getters and Setters for User Class
     */
    public String getUserID() {
        return userID;
    } //removed excess semicolon

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public String getDOB() {
        return DOB;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    public void setDOB(String DOB) {
        this.DOB = DOB;
    }

    /**
     * toString
     */
    @Override
    public String toString() {
        return "User{" +
                "userID='" + userID + '\'' +
                ", userName='" + userName + '\'' +
                ", userEmail='" + userEmail + '\'' +
                ", userPassword='" + userPassword + '\'' +
                ", DOB='" + DOB + '\'' +
                '}';
    }
}
