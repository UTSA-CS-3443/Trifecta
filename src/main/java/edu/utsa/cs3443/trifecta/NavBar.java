package edu.utsa.cs3443.trifecta;

import edu.utsa.cs3443.trifecta.modules.Better;
import edu.utsa.cs3443.trifecta.modules.UserStore;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * The black TRIFECTA menu bar shown at the top of every screen after login.
 * SceneSwitcher adds it automatically, so FXML files don't need to include it.
 */
public final class NavBar {

    /** Height the bar adds to a screen */
    public static final double HEIGHT = 52;

    /** Size used for the main screens when the window isn't full screen / maximized */
    public static final double SCREEN_WIDTH = 900;
    public static final double SCREEN_HEIGHT = 560;

    /** Menu buttons: text and the FXML file each one opens */
    private static final String[][] PAGES = {
            {"Dashboard", "dashboard-screen.fxml"},
            {"Markets", "markets-screen.fxml"},
            {"Results", "results-screen.fxml"},
            {"Wallet", "wallet-screen.fxml"},
            {"Profile", "profile-screen.fxml"},
    };

    private static final String BUTTON_STYLE =
            "-fx-background-color: transparent; -fx-text-fill: #d1d5db; -fx-font-size: 13; -fx-cursor: hand;";
    private static final String CURRENT_STYLE =
            "-fx-background-color: #374151; -fx-text-fill: white; -fx-font-size: 13; -fx-font-weight: bold;"
                    + " -fx-background-radius: 4;";

    /** Balance label of the bar currently showing (so it can be refreshed after a bet) */
    private static Label balanceLabel;

    private NavBar() { }

    /**
     * Puts the menu bar above a screen.
     */
    static Parent wrap(Parent page, Stage stage, String currentFxml) {
        HBox bar = new HBox(6);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 14, 10, 14));
        bar.setMinHeight(HEIGHT);
        bar.setPrefHeight(HEIGHT);
        bar.setStyle("-fx-background-color: #1f2937;");

        Label logo = new Label("TRIFECTA");
        logo.setStyle("-fx-text-fill: white; -fx-font-size: 18; -fx-font-weight: bold;");
        Region gap = new Region();
        gap.setPrefWidth(16);
        bar.getChildren().addAll(logo, gap);

        for (String[] menuItem : PAGES) {
            String name = menuItem[0];
            String fxml = menuItem[1];
            Button button = new Button(name);
            button.setStyle(fxml.equals(currentFxml) ? CURRENT_STYLE : BUTTON_STYLE);
            button.setOnAction(e -> go(stage, fxml, name));
            bar.getChildren().add(button);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label();
        userLabel.setStyle("-fx-text-fill: #d1d5db;");
        Better user = UserStore.getCurrentUser();
        if (user != null) {
            userLabel.setText(user.getUserName());
        }

        balanceLabel = new Label();
        balanceLabel.setStyle("-fx-text-fill: #4ade80; -fx-font-weight: bold;");
        refresh();

        Button fullScreen = new Button();
        fullScreen.textProperty().bind(Bindings.when(stage.fullScreenProperty())
                .then("Exit Full Screen").otherwise("Full Screen"));
        fullScreen.setOnAction(e -> stage.setFullScreen(!stage.isFullScreen()));

        Button logout = new Button("Log Out");
        logout.setOnAction(e -> {
            UserStore.logout();
            go(stage, "login-screen.fxml", "Login", 400, 350);
        });

        bar.getChildren().addAll(spacer, userLabel, balanceLabel, fullScreen, logout);

        BorderPane root = new BorderPane();
        root.setTop(bar);
        root.setCenter(page);
        return root;
    }

    /**
     * Updates the wallet balance in the bar (call after anything that changes it).
     */
    public static void refresh() {
        Better user = UserStore.getCurrentUser();
        if (balanceLabel != null && user != null) {
            balanceLabel.setText(String.format("Wallet: $%.2f", user.getWallet().getBalance()));
        }
    }

    /**
     * Opens one of the main screens.
     */
    public static void go(Stage stage, String fxml, String name) {
        go(stage, fxml, "Trifecta - " + name, SCREEN_WIDTH, SCREEN_HEIGHT);
    }

    private static void go(Stage stage, String fxml, String title, double width, double height) {
        try {
            SceneSwitcher.switchTo(stage, fxml, title, width, height);
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
