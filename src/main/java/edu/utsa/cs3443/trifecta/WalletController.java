package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.time.YearMonth;

/**
 * Controller for wallet-screen.fxml
 * Wallet balance, deposit/withdraw with a card, saved cards,
 * which payment method pays for bets, and the transaction history.
 */
public class WalletController extends NavController {

    @FXML private Label walletBalanceLabel;

    // money in / out
    @FXML private ComboBox<CreditCard> cardCombo;
    @FXML private TextField amountField;
    @FXML private Text moneyMessageText;

    // which method pays for bets
    @FXML private ComboBox<PaymentMethod> payWithCombo;

    // saved cards
    @FXML private ListView<CreditCard> cardsList;
    @FXML private TextField cardHolderField;
    @FXML private TextField cardNumberField;
    @FXML private TextField expiryField;
    @FXML private PasswordField cvvField;
    @FXML private Text cardMessageText;

    // history
    @FXML private ListView<PaymentRecord> historyList;

    @FXML
    public void initialize() {
        refreshAll();
    }

    private void refreshAll() {
        refreshTopBar();
        Better user = getUser();
        if (user == null) return;
        Wallet wallet = user.getWallet();

        walletBalanceLabel.setText(String.format("$%.2f", wallet.getBalance()));

        cardsList.getItems().setAll(user.getCards());
        cardCombo.getItems().setAll(user.getCards());
        if (!user.getCards().isEmpty() && cardCombo.getValue() == null) {
            cardCombo.setValue(user.getCards().get(0));
        }

        payWithCombo.getItems().clear();
        payWithCombo.getItems().add(wallet);
        payWithCombo.getItems().addAll(user.getCards());
        payWithCombo.setValue(user.getPaymentMethod());

        historyList.getItems().setAll(wallet.getHistory());
    }

    /**
     * Runs when "Deposit" is pressed: card -> wallet
     */
    @FXML
    protected void handleDeposit(ActionEvent event) {
        CreditCard card = cardCombo.getValue();
        Double amount = parseAmount();
        if (card == null) { showMessage(moneyMessageText, "Add a card first, then choose it.", true); return; }
        if (amount == null) { showMessage(moneyMessageText, "Enter a valid amount.", true); return; }
        if (amount > 10000) { showMessage(moneyMessageText, "Deposits are limited to $10,000 at a time.", true); return; }

        Wallet wallet = getUser().getWallet();
        if (card.processPayment(amount) && wallet.deposit(amount)) {
            wallet.log("Deposit", amount, card, true);
            showMessage(moneyMessageText, String.format("Deposited $%.2f.", amount), false);
        } else {
            wallet.log("Deposit", amount, card, false);
            showMessage(moneyMessageText, "The card declined the payment.", true);
        }
        UserStore.saveAll();
        amountField.clear();
        refreshAll();
    }

    /**
     * Runs when "Withdraw" is pressed: wallet -> card
     */
    @FXML
    protected void handleWithdraw(ActionEvent event) {
        CreditCard card = cardCombo.getValue();
        Double amount = parseAmount();
        if (card == null) { showMessage(moneyMessageText, "Choose a card to send the money to.", true); return; }
        if (amount == null) { showMessage(moneyMessageText, "Enter a valid amount.", true); return; }

        Wallet wallet = getUser().getWallet();
        if (!wallet.withdraw(amount)) {
            showMessage(moneyMessageText, "You can't withdraw more than your balance.", true);
            return;
        }
        wallet.log("Withdrawal", -amount, card, true);
        UserStore.saveAll();
        showMessage(moneyMessageText, String.format("Withdrew $%.2f to %s.", amount, card), false);
        amountField.clear();
        refreshAll();
    }

    /**
     * Runs when "Use for Bets" is pressed
     */
    @FXML
    protected void handleSetPayWith(ActionEvent event) {
        PaymentMethod method = payWithCombo.getValue();
        if (method == null) {
            showMessage(moneyMessageText, "Choose how to pay for bets.", true);
            return;
        }
        getUser().updatePaymentHistory(method);
        showMessage(moneyMessageText, "Bets will now be paid with: " + method
                + ". Winnings always go to your wallet.", false);
        refreshAll();
    }

    /**
     * Runs when "Add Card" is pressed. Only the last four digits are stored.
     */
    @FXML
    protected void handleAddCard(ActionEvent event) {
        String holder = cardHolderField.getText().trim();
        String number = cardNumberField.getText().replaceAll("[\\s-]", "");
        String expiry = expiryField.getText().trim();
        String cvv = cvvField.getText().trim();

        if (holder.isEmpty() || number.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
            showMessage(cardMessageText, "Fill in every card field.", true);
            return;
        }
        if (!number.matches("\\d{13,19}")) {
            showMessage(cardMessageText, "Card number must be 13-19 digits.", true);
            return;
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            showMessage(cardMessageText, "Expiration must look like MM/YY.", true);
            return;
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3));
        if (YearMonth.of(year, month).isBefore(YearMonth.now())) {
            showMessage(cardMessageText, "That card is expired.", true);
            return;
        }
        if (!cvv.matches("\\d{3,4}")) {
            showMessage(cardMessageText, "CVV must be 3 or 4 digits.", true);
            return;
        }

        CreditCard card = new CreditCard(holder, number.substring(number.length() - 4), expiry);
        getUser().addCard(card);
        cardCombo.setValue(card);

        cardHolderField.clear();
        cardNumberField.clear();
        expiryField.clear();
        cvvField.clear();
        showMessage(cardMessageText, "Added " + card, false);
        refreshAll();
    }

    /**
     * Runs when "Remove Selected" is pressed
     */
    @FXML
    protected void handleRemoveCard(ActionEvent event) {
        CreditCard selected = cardsList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage(cardMessageText, "Select a card to remove.", true);
            return;
        }
        getUser().removeCard(selected);
        if (cardCombo.getValue() == selected) {
            cardCombo.setValue(null);
        }
        showMessage(cardMessageText, "Card removed.", false);
        refreshAll();
    }

    private Double parseAmount() {
        try {
            double value = Double.parseDouble(amountField.getText().trim().replace("$", ""));
            return value > 0 ? Math.round(value * 100) / 100.0 : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showMessage(Text target, String message, boolean isError) {
        target.setFill(isError ? Color.FIREBRICK : Color.GREEN);
        target.setText(message);
    }
}
