package ser322group3.soundwave;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import ser322group3.soundwave.ui.DialogUtils;

import java.io.IOException;
import java.sql.SQLException;

public class Main  extends Application {
    private Stage stage;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;
        
        // Show the database login dialog
        showLoginDialog();
    }

    private void showLoginDialog() {
        DialogUtils.DatabaseCredentials credentials = DialogUtils.showDatabaseLoginDialog();
        
        if (credentials == null) {
            // User cancelled the dialog
            quit();
            return;
        }
        
        try {
            // Try to initialize the database connection with the provided credentials
            DatabaseManager.initialize(credentials);
            
            // If successful, show the main application
            showMainApp();
            
        } catch (SQLException e) {
            // Show error dialog and ask if user wants to retry
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Connection Error");
            alert.setHeaderText("Failed to connect to database");
            alert.setContentText("Error: " + e.getMessage() + "\n\nPlease check your connection details and try again.");
            ButtonType retryButton = new ButtonType("Retry");
            ButtonType exitButton = new ButtonType("Exit");
            alert.getButtonTypes().setAll(retryButton, exitButton);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == retryButton) {
                    // Show login dialog again
                    showLoginDialog();
                } else {
                    // User chose to exit
                    quit();
                }
            });
        } catch (IOException e) {
            // Error loading the main application
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Application Error");
            alert.setHeaderText("Failed to load main application");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
            quit();
        }
    }

    private void showMainApp() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("main-app.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("SoundWave v0.1");
        stage.setScene(scene);
        stage.show();
    }

    private void quit() {
        DatabaseManager.close();
        stage.close();
        Platform.exit();
        System.exit(0);
    }
}