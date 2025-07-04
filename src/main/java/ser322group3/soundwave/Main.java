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

         // Loop until successful login or quit
        stage.hide();
        while (true) {
            boolean loggedIn = DialogUtils.showLoginDialog();
            if (loggedIn) {
                showMainApp();
                return;
            }
        }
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

    private void quit() {
        DatabaseManager.closeConnection();
        stage.close();
        Platform.exit();
        System.exit(0);
    }
    
}