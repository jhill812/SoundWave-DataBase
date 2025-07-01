package ser322group3.soundwave;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main  extends Application {
    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;
        // start the LogIn process here.
        // if it succeeds in creating the DatabaseManager, we can launch the main app
        // if it fails, notify the user so that they can try again, or quit.
        // The login frame should call back somehow to notify either way, which will either close
        // the application or run showMainApp.

        // showLoginDialog();

        // for basic UI testing, I'm skipping to load the main app
        showMainApp();
    }

    private void showMainApp() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main-app.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("SoundWave v0.1");
        stage.setScene(scene);
        stage.show();
    }

    private void quit() {
        stage.close();
        Platform.exit();
        System.exit(0);
    }
}