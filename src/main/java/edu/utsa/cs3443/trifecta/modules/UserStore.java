package edu.utsa.cs3443.trifecta.modules;

import java.io.*;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Keeps track of registered users and saves them to users.csv
 * so accounts survive after the app is closed.
 * CSV format: userID,userName,userEmail,userPassword,DOB
 */
public class UserStore {

    private static final String FILE_NAME = "users.csv";
    private static final ArrayList<User> users = new ArrayList<>();
    private static boolean loaded = false;

    /** The user who is currently signed in (null if nobody). */
    private static User currentUser;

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
                if (parts.length == 5) {
                    users.add(new User(parts[0], parts[1], parts[2], parts[3], parts[4]));
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE_NAME + ": " + e.getMessage());
        }
    }

    /**
     * Returns the user with this username, or null if none exists.
     */
    public static User findByUserName(String userName) {
        load();
        for (User u : users) {
            if (u.getUserName().equalsIgnoreCase(userName)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Returns the user if the username and password match, otherwise null.
     */
    public static User authenticate(String userName, String password) {
        User u = findByUserName(userName);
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
    public static User register(String userName, String email, String password, String dob) {
        load();
        if (findByUserName(userName) != null) {
            return null;
        }

        String id = UUID.randomUUID().toString().substring(0, 8);
        User newUser = new User(id, userName, email, password, dob);
        users.add(newUser);

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            writer.println(id + "," + userName + "," + email + "," + password + "," + dob);
        } catch (IOException e) {
            System.out.println("Could not save user: " + e.getMessage());
        }
        return newUser;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }
}
