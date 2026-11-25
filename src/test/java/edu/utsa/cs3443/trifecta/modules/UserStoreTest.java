package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.ArrayList;


import static org.junit.jupiter.api.Assertions.*;

public class UserStoreTest {

    private static final Path FILE = Paths.get("users.csv");
    private byte[] backup;

    @BeforeEach
    void setUp() throws Exception {
        backup = Files.exists(FILE) ? Files.readAllBytes(FILE) : null;
        Files.deleteIfExists(FILE);
        resetState();
    }

    @AfterEach
    void tearDown() throws Exception {
        Files.deleteIfExists(FILE);
        if (backup != null) {
            Files.write(FILE, backup);
        }
        resetState();
    }

    private static void resetState() throws Exception {
        Field loaded = UserStore.class.getDeclaredField("loaded");
        loaded.setAccessible(true);
        loaded.setBoolean(null, false);

        Field users = UserStore.class.getDeclaredField("users");
        users.setAccessible(true);
        ((ArrayList<?>) users.get(null)).clear();

        UserStore.logout();
    }

    @Test
    void registerCreatesUserWithGivenFields() {
        User u = UserStore.register("bobby", "bobby@utsa.edu", "pass", "12/25/2004");
        assertNotNull(u);
        assertEquals("bobby", u.getUserName());
        assertEquals("bobby@utsa.edu", u.getUserEmail());
        assertEquals(8, u.getUserID().length());
    }

    @Test
    void registerRejectsDuplicateUserName() {
        UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        assertNull(UserStore.register("BOBBY", "b@utsa.edu", "x", "01/01/1999"));
    }

    @Test
    void registeredUserCanBeFound() {
        User u = UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        assertSame(u, UserStore.findByUserName("bobby"));
        assertNull(UserStore.findByUserName("nobody"));
    }

    @Test
    void authenticateSucceedsWithCorrectCredentials() {
        User u = UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        assertSame(u, UserStore.authenticate("bobby", "pass"));
        assertSame(u, UserStore.getCurrentUser());
    }

    @Test
    void authenticateFailsWithWrongPassword() {
        UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        assertNull(UserStore.authenticate("bobby", "wrong"));
        assertNull(UserStore.getCurrentUser());
    }

    @Test
    void logoutClearsCurrentUser() {
        UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        UserStore.authenticate("bobby", "pass");
        UserStore.logout();
        assertNull(UserStore.getCurrentUser());
    }

    @Test
    void registerWritesUserToFile() throws Exception {
        User u = UserStore.register("bobby", "a@utsa.edu", "pass", "12/25/2004");
        assertEquals(u.getUserID() + ",bobby,a@utsa.edu,pass,12/25/2004",
                Files.readAllLines(FILE).get(0));
    }

    @Test
    void loadsUsersFromExistingFile() throws Exception {
        Files.writeString(FILE, "u0000001,alice,a@utsa.edu,pw1,01/01/2000\n");
        User alice = UserStore.findByUserName("alice");
        assertNotNull(alice);
        assertEquals("u0000001", alice.getUserID());
    }

}
