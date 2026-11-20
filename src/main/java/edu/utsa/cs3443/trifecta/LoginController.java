package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.User;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.io.IOException;

/**
 * Controller for login-screen.fxml
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Text messageText;

    /**
     * Runs when the "Sign In" button is pressed.
     */
    @FXML
    protected void handleSignIn(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter a username and password.");
            return;
        }

        User user = UserStore.authenticate(username, password);
        if (user == null) {
            showError("Invalid username or password.");
            passwordField.clear();
            return;
        }

        // Logged in: open the dashboard (bigger window to fit the games table).
        goTo("dashboard-screen.fxml", "Trifecta - Dashboard", 800, 550);
    }

    /**
     * Runs when the "Create an account" button is pressed.
     */
    @FXML
    protected void handleGoToSignUp(ActionEvent event) {
        goTo("signup-screen.fxml", "Sign Up", 400, 450);
    }

    private void goTo(String fxmlFile, String title, double width, double height) {
        try {
            SceneSwitcher.switchTo(SceneSwitcher.stageOf(messageText), fxmlFile, title, width, height);
        } catch (IOException e) {
            showError(e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        messageText.setFill(Color.FIREBRICK);
        messageText.setText(message);
    }
}