package edu.utsa.cs3443.trifecta;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class TrifectaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Goes through SceneSwitcher so the window is set up the same way as every other screen
        // (F11 = full screen, and full screen stays on when changing screens).
        SceneSwitcher.switchTo(stage, "login-screen.fxml", "Login", 400, 350);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
