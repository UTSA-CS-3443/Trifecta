package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.BetStatus;
import edu.utsa.cs3443.trifecta.modules.Better;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * Controller for profile-screen.fxml
 * Account info, betting stats, and changing email/password.
 */
public class ProfileController extends NavController {

    // account info
    @FXML private Label userNameValue;
    @FXML private Label userIdValue;
    @FXML private Label emailValue;
    @FXML private Label dobValue;
    @FXML private Label paymentValue;

    // stats
    @FXML private Label totalBetsValue;
    @FXML private Label pendingValue;
    @FXML private Label wonValue;
    @FXML private Label lostValue;
    @FXML private Label refundedValue;
    @FXML private Label wageredValue;
    @FXML private Label netProfitValue;

    // edit forms
    @FXML private TextField newEmailField;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Text messageText;

    @FXML
    public void initialize() {
        refreshProfile();
    }

    private void refreshProfile() {
        refreshTopBar();
        Better user = getUser();
        if (user == null) return;

        userNameValue.setText(user.getUserName());
        userIdValue.setText(user.getUserID());
        emailValue.setText(user.getUserEmail());
        dobValue.setText(user.getDOB());
        paymentValue.setText(String.valueOf(user.getPaymentMethod()));

        totalBetsValue.setText(String.valueOf(user.getBetHistory().size()));
        pendingValue.setText(String.valueOf(user.countBets(BetStatus.PENDING)));
        wonValue.setText(String.valueOf(user.countBets(BetStatus.WON)));
        lostValue.setText(String.valueOf(user.countBets(BetStatus.LOST)));
        refundedValue.setText(String.valueOf(user.countBets(BetStatus.CANCELLED)));
        wageredValue.setText(String.format("$%.2f", user.getTotalWagered()));

        double net = user.getNetProfit();
        netProfitValue.setText(String.format("%s$%.2f", net < 0 ? "-" : "+", Math.abs(net)));
        netProfitValue.setTextFill(net < 0 ? Color.FIREBRICK : Color.GREEN);
    }

    /**
     * Runs when "Update Email" is pressed
     */
    @FXML
    protected void handleUpdateEmail(ActionEvent event) {
        String email = newEmailField.getText().trim();
        if (!email.contains("@") || !email.contains(".") || email.contains(",")) {
            showMessage("Please enter a valid email.", true);
            return;
        }
        getUser().setUserEmail(email);
        UserStore.saveAll();
        newEmailField.clear();
        showMessage("Email updated.", false);
        refreshProfile();
    }

    /**
     * Runs when "Change Password" is pressed
     */
    @FXML
    protected void handleChangePassword(ActionEvent event) {
        Better user = getUser();
        String current = currentPasswordField.getText();
        String newPass = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!user.getUserPassword().equals(current)) {
            showMessage("Current password is wrong.", true);
            return;
        }
        if (newPass.length() < 6) {
            showMessage("New password must be at least 6 characters.", true);
            return;
        }
        if (newPass.contains(",")) {
            showMessage("Password cannot contain commas.", true);
            return;
        }
        if (!newPass.equals(confirm)) {
            showMessage("New passwords do not match.", true);
            return;
        }

        user.setUserPassword(newPass);
        UserStore.saveAll();
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        showMessage("Password changed.", false);
    }

    private void showMessage(String message, boolean isError) {
        messageText.setFill(isError ? Color.FIREBRICK : Color.GREEN);
        messageText.setText(message);
    }
}
