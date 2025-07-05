package ser322group3.soundwave.ui;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javafx.application.Platform;

public class DialogUtils {
    /**
     * Shows a parameter input dialog with the given field labels and description header.
     * @param title Dialog title
     * @param fieldLabels Ordered list of labels for input fields
     * @param headerText Description header text for dialog box
     * @return Ordered List of responses, or null if cancelled.
     */
    public static List<String> showParameterDialog(String title, List<String> fieldLabels, String headerText) {
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        // create input fields
        GridPane grid = new GridPane();
        List<TextField> textFields = new ArrayList<>();

            // arrange gridbox display
            for (int i = 0; i < fieldLabels.size(); i++) {
                Label label = new Label(fieldLabels.get(i));
                TextField textField = new TextField();
                textFields.add(textField);

                grid.add(label, 0, i);
                grid.add(textField, 1, i);
            }

        dialog.getDialogPane().setContent(grid);
        // set up built-in buttons
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // check button on click, if OK, stream the contents of textFields into a List
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return textFields.stream()
                        .map(TextField::getText)
                        .collect(Collectors.toList());
            }
            return null;
        });
        // we "maybe" get a list from the dialog box
        Optional<List<String>> result = dialog.showAndWait();
        // we return what was sent from the dialog, or nothing at all.
        return result.orElse(null);
    }

    public static List<String> showParameterDialog(String title, List<String> fieldLabels, List<String> dropdownOptions, String headerText) {
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        GridPane grid = new GridPane();
        List<String> input = new ArrayList<>();
        ComboBox<String> comboBox = new ComboBox<>();
        Label label = new Label(fieldLabels.get(0));



        comboBox.getItems().addAll(dropdownOptions);
        grid.add(label, 0, 0);
        grid.add(comboBox, 1, 0);
        input.add(comboBox.getValue());


        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return input;
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }


    /**
     * Creates an Error dialog that displays error information to the user.
     * @param message Message displayed to the user in the error box
     */
    public static void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Loads and displays Readme in a dialog box.
     */
    public static void showReadmeDialog() {
        try {
            String readmeContent = Files.readString(Paths.get("README.md"));

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Readme");
            alert.setHeaderText("SoundWave Documentation");

            TextArea textArea = new TextArea(readmeContent);
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setPrefSize(600,400);

            alert.getDialogPane().setContent(textArea);
            alert.showAndWait();
        } catch (IOException ioe) {
            showErrorDialog("Could not load README: " + ioe.getMessage());
        }
    }

    public static void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About SoundWave");
        alert.setHeaderText("SoundWave Music Database v0.1");
        alert.setContentText("A JavaFX application for managing music databases.\n\n" +
                "Developed by SER322 Group 3\n" +
                "Built with JavaFX and MySQL");
        alert.showAndWait();
    }

    /**
     * Shows a database connection dialog for user to enter database credentials
     */
    public static DatabaseCredentials showDatabaseLoginDialog() {
        Dialog<DatabaseCredentials> dialog = new Dialog<>();
        dialog.setTitle("Database Connection");
        dialog.setHeaderText("Enter your database connection details:");

        ButtonType connectButtonType = new ButtonType("Connect", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(connectButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("3306");
        TextField databaseField = new TextField("soundwave");
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();

        grid.add(new Label("Host:"), 0, 0);
        grid.add(hostField, 1, 0);
        grid.add(new Label("Port:"), 0, 1);
        grid.add(portField, 1, 1);
        grid.add(new Label("Database:"), 0, 2);
        grid.add(databaseField, 1, 2);
        grid.add(new Label("Username:"), 0, 3);
        grid.add(usernameField, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passwordField, 1, 4);

        Node connectButton = dialog.getDialogPane().lookupButton(connectButtonType);
        connectButton.setDisable(true);

        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
            connectButton.setDisable(newValue.trim().isEmpty());
        });

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(() -> usernameField.requestFocus());

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == connectButtonType) {
                return new DatabaseCredentials(
                    hostField.getText().trim(),
                    portField.getText().trim(),
                    databaseField.getText().trim(),
                    usernameField.getText().trim(),
                    passwordField.getText()
                );
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    /**
     * Simple data class to hold database credentials
     */
    public static class DatabaseCredentials {
        public final String host;
        public final String port;
        public final String database;
        public final String username;
        public final String password;

        public DatabaseCredentials(String host, String port, String database, String username, String password) {
            this.host = host;
            this.port = port;
            this.database = database;
            this.username = username;
            this.password = password;
        }

        public String getJdbcUrl() {
            return "jdbc:mysql://" + host + ":" + port + "/" + database;
        }
    }
}
