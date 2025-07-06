package ser322group3.soundwave;

import java.io.IOException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ser322group3.soundwave.ui.DialogUtils;
//import ser322group3.soundwave.ui.LoginController;

public class Main  extends Application {
    private Stage stage;
    private static Main instance;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;
        instance = this;

        logIn();
    }

    private void showMainApp() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main-app.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("SoundWave v0.1");
        stage.setScene(scene);
        stage.show();
    }
    
    public void returnToLogin() {
        stage.hide();
        logIn();
    }

    // refactored out to have a unified logIn method. This one was pulled from returnToLogin, which
    // had correct handling of NULL values returned from showLoginDialog.
    private void logIn() {
        while (true) {
            Boolean success = DialogUtils.showLoginDialog();
            if (Boolean.TRUE.equals(success)) {
                try {
                    showMainApp();
                    return;
                } catch (IOException e) {
                    DialogUtils.showErrorDialog("Failed to reload main app: " + e.getMessage());
                }
            } else if (success == null) {
                quit();
                return;
            }
            // If login fails, loop again
        }
    }

    public static Main getInstance() {
        return instance;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void quit() {
        DatabaseManager.closeConnection();
        stage.close();
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void stop() {
        DatabaseManager.closeConnection();
    }
    
}