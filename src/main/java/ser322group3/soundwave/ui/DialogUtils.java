package ser322group3.soundwave.ui;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    /**
     * Creates an Error dialog that displays error information to the user.
     * @param message Message displayed to the user in the error box
     */
    public static void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
