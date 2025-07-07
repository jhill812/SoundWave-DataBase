package ser322group3.soundwave.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ser322group3.soundwave.DatabaseManager;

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
            TextField textField;
            if (fieldLabels.get(i).toLowerCase().contains("password")) {
                textField = new PasswordField();
            } else {
                textField = new TextField();
            }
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

    /**
     * Shows a parameter input dialog with the given field labels and description header.
     * This implementation provides a dialog box with a dropdown menu instead of text field.
     * @param title Dialog title
     * @param fieldLabels Ordered list of labels for input fields
     * @param dropdownOptions List of options for the dropdown menu.
     * @param headerText Description header text for dialog box
     * @return Ordered List of responses, or null if cancelled.
     */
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


        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                input.add(comboBox.getValue());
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
        alert.setTitle("About");
        alert.setHeaderText("SoundWave 0.1");
        Label label = new Label("""
                SoundWave is a project created for SER 322 : Principles of Database Management at ASU in Summer of 2025.
              
                This project is meant to demonstrate an understanding of how to use JDBC and MySQL to design and interact with a database whose domain is of our choosing.
                
                This project was created as a group by:
                \tHank Atherton
                \tZackery Schaadt
                \tJonathon Hill
                \tDiego Mardian
                """);
        label.setWrapText(true);
        label.setPrefSize(300,270);

        alert.getDialogPane().setContent(label);
        alert.showAndWait();
    }


    public static void showSuccessDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setContentText(message);
        alert.showAndWait();
    }
                                
    public static Boolean showLoginDialog() {
        List<String> fields = List.of("Database Name", "Username", "Password");
        List<String> input = showParameterDialog("Login to SoundWave", fields, "Enter database credentials below:");

        if (input == null || input.size() < 3) {
            return null; // user cancelled
        }

        String db = input.get(0).trim();
        String user = input.get(1).trim();
        String pass = input.get(2);
        String url = "jdbc:mysql://localhost:3306/" + db;

        boolean connected = DatabaseManager.initialize(url, user, pass);

        if (!connected) {
            String error = DatabaseManager.getLastError().toLowerCase();

            if (error.contains("access denied")) {
                showErrorDialog("Incorrect username or password.");
            } else if (error.contains("unknown database")) {
                showErrorDialog("The database '" + db + "' doesn't exist.");
            } else if (error.contains("communications link failure")) {
                showErrorDialog("Could not connect to MySQL server on localhost:3306.");
            } else {
                showErrorDialog("Connection failed:\n" + error);
            }
             return false;
        }
        return true;
    }

    /**
     * Creates a dialog box that has a dropdown selector of strings mapped to integers (such as ArtistIDs).
     * Useful for doing updates or deletes on existing data.
     * @param title Title of dialog box
     * @param headerText Header text of dialog box
     * @param fieldLabels List of field prompts for text entry
     * @param dropdownOptions String->Int pairs of values for the dropdown menu
     * @param dropdownLabel Label name of dropdown menu
     * @return A list of strings starting with the integer from the dropdown, followed by each field in order of entry.
     */
    public static List<String> showParameterDialogWithIdMappedDropdown(String title,
                                                                       String headerText,
                                                                       List<String> fieldLabels,
                                                                       Map<String, Integer> dropdownOptions,
                                                                       String dropdownLabel) {
        Dialog<List<String>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        GridPane grid = new GridPane();
        List<TextField> textFields = new ArrayList<>();
        ComboBox<String> dropdown = null;

        int row = 0;

        // add dropdown first
        if (dropdownOptions != null && !dropdownOptions.isEmpty()) {
            Label dropLabel = new Label(dropdownLabel);
            dropdown = new ComboBox<>();
            dropdown.getItems().addAll(dropdownOptions.keySet());
            dropdown.setValue(dropdown.getItems().get(0));

            grid.add(dropLabel, 0, row);
            grid.add(dropdown, 1, row);
            row++;
        }

        // add text fields
        for (String fieldLabel : fieldLabels) {
            Label label = new Label(fieldLabel);
            TextField textField = new TextField();
            textFields.add(textField);
            grid.add(label, 0, row);
            grid.add(textField, 1, row);
            row++;
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final ComboBox<String> finalDropdown = dropdown;
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                List<String> results = new ArrayList<>();

                if (finalDropdown != null) {
                    String selected = finalDropdown.getValue();
                    Integer id = dropdownOptions.get(selected);
                    results.add(String.valueOf(id));
                }

                textFields.stream().map(TextField::getText).forEach(results::add);
                return results;
            }
            return null;
        });

        Optional<List<String>> result = dialog.showAndWait();
        return result.orElse(null);
    }
}
