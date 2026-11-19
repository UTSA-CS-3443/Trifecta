package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.User;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;

/**
 * Controller for signup-screen.fxml
 */
public class SignUpController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private DatePicker dobPicker;
    @FXML private Text messageText;

    /**
     * Runs when the "Create Account" button is pressed.
     */
    @FXML
    protected void handleCreateAccount(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();
        LocalDate dob = dobPicker.getValue();

        // ---- validation ----
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || dob == null) {
            showError("Please fill in every field.");
            return;
        }
        if (username.contains(",") || email.contains(",") || password.contains(",")) {
            showError("Fields cannot contain commas.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            showError("Please enter a valid email.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }
        if (Period.between(dob, LocalDate.now()).getYears() < 21) {
            showError("You must be 21 or older to sign up.");
            return;
        }

        // ---- create the account ----
        User newUser = UserStore.register(username, email, password, dob.toString());
        if (newUser == null) {
            showError("That username is already taken.");
            return;
        }

        messageText.setFill(Color.GREEN);
        messageText.setText("Account created! You can now sign in.");
        clearForm();
    }

    /**
     * Runs when the "Back to Login" button is pressed.
     */
    @FXML
    protected void handleBackToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(TrifectaApplication.class.getResource("../../../../../../../../../../login-screen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 350);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Login");
            stage.setScene(scene);
        } catch (IOException e) {
            showError("Could not open the login screen.");
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        messageText.setFill(Color.FIREBRICK);
        messageText.setText(message);
    }

    private void clearForm() {
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        dobPicker.setValue(null);
    }
}
