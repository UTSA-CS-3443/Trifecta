package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.User;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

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

        messageText.setFill(Color.GREEN);
        messageText.setText("Welcome, " + user.getUserName() + "!");

        try {
            FXMLLoader loader = new FXMLLoader(TrifectaApplication.class.getResource("dashboard-screen.fxml"));
            Scene scene = new Scene(loader.load(), 500, 450);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Trifecta");
            stage.setScene(scene);
        } catch (IOException e) {
            showError("Could not open the dashboard.");
            e.printStackTrace();
        }
    }

    /**
     * Runs when the "Create an account" button is pressed.
     */
    @FXML
    protected void handleGoToSignUp(ActionEvent event) {
        switchScene(event, "signup-screen.fxml", "Sign Up");
    }

    private void showError(String message) {
        messageText.setFill(Color.FIREBRICK);
        messageText.setText(message);
    }

    /**
     * Loads another FXML file into the same window.
     */
    private void switchScene(ActionEvent event, String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(TrifectaApplication.class.getResource(fxmlFile));
            Scene scene = new Scene(loader.load(), 400, 450);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(scene);
        } catch (IOException e) {
            showError("Could not open " + fxmlFile);
            e.printStackTrace();
        }
    }
}
