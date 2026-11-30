package edu.utsa.cs3443.trifecta.modules;

import java.io.*;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Keeps track of registered users and saves them to users.csv
 * so accounts (and wallet balances) survive after the app is closed.
 * CSV format: userID,userName,userEmail,userPassword,DOB,balance
 * (older 5-column rows still load, with a $0 balance)
 *
 * Every account is a Better, so it has a Wallet and can place bets.
 */
public class UserStore {

    private static final String FILE_NAME = "users.csv";
    private static final ArrayList<Better> users = new ArrayList<>();
    private static boolean loaded = false;

    /** The user who is currently signed in (null if nobody). */
    private static Better currentUser;

    /**
     * Reads users.csv into memory (only the first time it's called).
     */
    private static void load() {
        if (loaded) return;
        loaded = true;

        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                Better better = new Better(parts[0], parts[1], parts[2], parts[3], parts[4], null);
                if (parts.length >= 6) {
                    try {
                        better.getWallet().deposit(Double.parseDouble(parts[5]));
                    } catch (NumberFormatException e) {
                        System.err.println("Bad balance for " + parts[1] + ", starting at $0");
                    }
                }
                users.add(better);
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE_NAME + ": " + e.getMessage());
        }
    }

    /**
     * Rewrites the whole file. Call after a balance, email or password changes.
     */
    public static void saveAll() {
        load();
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            for (Better u : users) {
                writer.println(u.getUserID() + "," + u.getUserName() + "," + u.getUserEmail() + ","
                        + u.getUserPassword() + "," + u.getDOB() + ","
                        + String.format("%.2f", u.getWallet().getBalance()));
            }
        } catch (IOException e) {
            System.out.println("Could not save users: " + e.getMessage());
        }
    }

    /**
     * Returns the user with this username, or null if none exists.
     */
    public static Better findByUserName(String userName) {
        load();
        for (Better u : users) {
            if (u.getUserName().equalsIgnoreCase(userName)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Returns the user if the username and password match, otherwise null.
     */
    public static Better authenticate(String userName, String password) {
        Better u = findByUserName(userName);
        if (u != null && u.getUserPassword().equals(password)) {
            currentUser = u;
            return u;
        }
        return null;
    }

    /**
     * Creates a new user, saves it to the file, and returns it.
     * Returns null if the username is already taken.
     */
    public static Better register(String userName, String email, String password, String dob) {
        load();
        if (findByUserName(userName) != null) {
            return null;
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        Better newUser = new Better(id, userName, email, password, dob, null);
        users.add(newUser);
        saveAll();
        return newUser;
    }

    public static Better getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }
}
