package edu.utsa.cs3443.trifecta.modules;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("01", "bobby", "abc@gmail.com", "pass", "12/25/2004");
    }

    @Test
    void constructorStoresUserID() {
        assertEquals("01", user.getUserID());
    }

    @Test
    void constructorStoresUserName() {
        assertEquals("bobby", user.getUserName());
    }

    @Test
    void constructorStoresUserEmail() {
        assertEquals("abc@gmail.com", user.getUserEmail());
    }

    @Test
    void constructorStoresUserPassword() {
        assertEquals("pass", user.getUserPassword());
    }

    @Test
    void constructorStoresDOB() {
        assertEquals("12/25/2004", user.getDOB());
    }

    @Test
    void setUserIDUpdatesID() {
        user.setUserID("99");
        assertEquals("99", user.getUserID());
    }

    @Test
    void setUserNameUpdatesName() {
        user.setUserName("newname");
        assertEquals("newname", user.getUserName());
    }

    @Test
    void setUserEmailUpdatesEmail() {
        user.setUserEmail("new@utsa.edu");
        assertEquals("new@utsa.edu", user.getUserEmail());
    }

    @Test
    void setUserPasswordUpdatesPassword() {
        user.setUserPassword("newpass");
        assertEquals("newpass", user.getUserPassword());
    }

    @Test
    void setDOBUpdatesDOB() {
        user.setDOB("01/02/2000");
        assertEquals("01/02/2000", user.getDOB());
    }

    @Test
    void settersDoNotAffectOtherFields() {
        user.setUserName("changed");
        assertEquals("01", user.getUserID());
        assertEquals("abc@gmail.com", user.getUserEmail());
        assertEquals("pass", user.getUserPassword());
        assertEquals("12/25/2004", user.getDOB());
    }

    @Test
    void toStringContainsUserID() {
        assertTrue(user.toString().contains("userID='01'"));
    }

    @Test
    void toStringContainsUserName() {
        assertTrue(user.toString().contains("userName='bobby'"));
    }

    @Test
    void toStringContainsUserEmail() {
        assertTrue(user.toString().contains("userEmail='abc@gmail.com'"));
    }

    @Test
    void toStringContainsDOB() {
        assertTrue(user.toString().contains("DOB='12/25/2004'"));
    }

    @Test
    void toStringStartsWithUserLabel() {
        assertTrue(user.toString().startsWith("User{"));
    }

    @Test
    void toStringDoesNotExposePassword() {
        assertFalse(user.toString().contains("pass"));
    }

    @Test
    void toStringReflectsUpdates() {
        user.setUserName("updated");
        assertTrue(user.toString().contains("userName='updated'"));
    }

    @Test
    void nullValuesAreAccepted() {
        User empty = new User(null, null, null, null, null);
        assertNull(empty.getUserID());
        assertNull(empty.getUserName());
        assertNull(empty.getUserEmail());
        assertNull(empty.getUserPassword());
        assertNull(empty.getDOB());
    }

    @Test
    void emptyStringsAreAccepted() {
        User blank = new User("", "", "", "", "");
        assertEquals("", blank.getUserName());
        assertEquals("", blank.getUserEmail());
    }

}
