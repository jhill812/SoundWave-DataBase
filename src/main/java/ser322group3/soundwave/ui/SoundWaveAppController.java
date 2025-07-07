package ser322group3.soundwave.ui;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import ser322group3.soundwave.DatabaseManager;
import ser322group3.soundwave.Main;
import ser322group3.soundwave.queries.AlbumQueries;
import ser322group3.soundwave.queries.AlbumSongQueries;
import ser322group3.soundwave.queries.ArtistQueries;
import ser322group3.soundwave.queries.ArtistSongQueries;
import ser322group3.soundwave.queries.GenreQueries;
import ser322group3.soundwave.queries.MusicQueries;
import ser322group3.soundwave.queries.SongQueries;


public class SoundWaveAppController {
    @FXML
    private TableView<List<String>> mainTable;

    @FXML
    public void onLogoutClick(ActionEvent actionEvent) {
        try {
            // 1. Close DB connection
            DatabaseManager.closeConnection();

            // 2. Get the stage
            Stage stage = (Stage) mainTable.getScene().getWindow();

            // 3. Show the login dialog again
            Main.getInstance().returnToLogin();

        } catch (Exception e) {
            DialogUtils.showErrorDialog("Error during logout: " + e.getMessage());
        }
    }

    @FXML
    public void onQuitClick(ActionEvent actionEvent) {
        Main.getInstance().quit();
    }

    @FXML
    public void onReadmeClick(ActionEvent actionEvent) {
        DialogUtils.showReadmeDialog();
    }

    @FXML
    public void onAboutClick(ActionEvent actionEvent) {
        DialogUtils.showAboutDialog();
    }

    /**
     * This is an example of how to hook and execute a query via the UI.<br><br>
     * The first step is to write a method like this, that calls the dialog box
     * for the given query, executes the query with the given information, and
     * updates the table using the <code>populateMainTable()</code> method.<br><br>
     * The second step is to go to <code>main-app.fxml</code> and find the query
     * menu button in question. In the <code>MenuItem</code> tag, add an
     * <code>OnAction</code> parameter with the value <code>#methodName</code>.
     * This hooks the UI element's onAction event to this method.<br><br>
     * Once this is all done, we have a functioning query that updates the UI
     * dynamically.
     * @param actionEvent Unused, generally in this context. Contains event information
     *                    for the button click.
     */
    @FXML
    public void runQueryGeneric(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Albums with Artist",
                Arrays.asList("Artist Name"),
                "Enter Artist Name to Search for Albums");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = MusicQueries.findAlbumsWithArtists(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void songsByGenreOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Songs By Genre",
                Arrays.asList("Genre Name"),
                "Enter Genre Name to Search");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = MusicQueries.findSongsByGenre(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void albumsByLabelOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Albums By Label",
                Arrays.asList("Label Name"),
                "Enter Label Name to Search");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = MusicQueries.findAlbumsByLabel(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void searchArtistsStatsOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Get Stats By Artist",
                Arrays.asList("Artist Name"),
                "Enter Artist Name to Search for Stats");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = ArtistQueries.searchArtistsWithStats(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void createArtistOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Create new Artist",
                Arrays.asList("Artist Name", "Artist Bio", "Established Year"),
                "");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                boolean result = ArtistQueries.insertArtist(
                        DatabaseManager.getConnection(), parameters.get(0),
                        parameters.get(1), parameters.get(2));
                if (result) {
                    DialogUtils.showSuccessDialog("Artist added successfully!");
                } else {
                    DialogUtils.showErrorDialog("Internal Artist Error");
                }
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

   @FXML
public void deleteArtistOnClick(ActionEvent actionEvent) {
    try {
        // Step 1: Get all artists from the database
        List<List<String>> artists = ArtistQueries.getAllArtistsWithIds(DatabaseManager.getConnection());
        Map<String, Integer> artistOptions = new HashMap<>();
        for (List<String> artist : artists) {
            int id = Integer.parseInt(artist.get(0));
            String name = artist.get(1);
            artistOptions.put(name, id);
        }

        // Step 2: Show dialog with dropdown
        List<String> results = DialogUtils.showParameterDialogWithIdMappedDropdown(
                "Delete Artist",
                "Select an artist to permanently delete:",
                List.of(),  // No additional text fields
                artistOptions,
                "Artist:");

        // Step 3: Run delete if input is valid
        if (results != null && !results.isEmpty()) {
            int artistId = Integer.parseInt(results.get(0));
            boolean success = ArtistQueries.deleteArtist(DatabaseManager.getConnection(), artistId);
            if (success) {
                DialogUtils.showSuccessDialog("Artist deleted successfully!");
            } else {
                DialogUtils.showErrorDialog("Artist could not be deleted.");
            }
        }

    } catch (SQLException sqle) {
        DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
    }
}

    public void updateArtistBioOnClick(ActionEvent actionEvent) {
        try {
            // get artistIDs paired with Names
            List<List<String>> artists = ArtistQueries.getAllArtistsWithIds(DatabaseManager.getConnection());
            Map<String, Integer> artistOptions = new HashMap<>();
            // map them
            for (List<String> artist : artists) {
                int id = Integer.parseInt(artist.get(0));
                String name = artist.get(1);
                artistOptions.put(name, id);
            }
            // present them
            List<String> results = DialogUtils.showParameterDialogWithIdMappedDropdown(
                    "Update Artist Bio",
                    "Select an artist and enter a new biography:",
                    Arrays.asList("New Bio:"),
                    artistOptions,
                    "Artist:");
            if (results != null && results.size() >= 2) {
                int artistId = Integer.parseInt(results.get(0));
                String newBio = results.get(1);

                boolean success = ArtistQueries.updateArtistBio(
                        DatabaseManager.getConnection(), artistId, newBio);
                if (success) {
                    DialogUtils.showSuccessDialog("Artist updated successfully!");
                }
            }
        } catch (SQLException sqle) {
            DialogUtils.showErrorDialog("Update error: " + sqle.getMessage());
        }
    }

    public void populateMainTable(List<List<String>> resultsWithHeaders) {
        if (resultsWithHeaders == null || resultsWithHeaders.isEmpty()) return;

        mainTable.getColumns().clear();

        // first row is the headers
        List<String> headers = resultsWithHeaders.get(0);
        List<List<String>> dataRows = resultsWithHeaders.subList(1, resultsWithHeaders.size());

        // create the columns from input data
        for (int i = 0; i < headers.size(); i++) {
            final int columnIndex = i;
            TableColumn<List<String>, String> column = new TableColumn<>(headers.get(i));
            column.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().get(columnIndex)));
            mainTable.getColumns().add(column);
        }

        ObservableList<List<String>> data = FXCollections.observableArrayList(dataRows);
        mainTable.setItems(data);
    }

    @FXML
    public void songsByArtistOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Songs By Artist",
                Arrays.asList("Artist Name"),
                "Enter Artist Name to Search");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = ArtistSongQueries.findSongsByArtist(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void artistsBySongOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Artists By Song",
                Arrays.asList("Song Title"),
                "Enter Song Title to Search");
        if (parameters != null && !parameters.isEmpty()) {
            try {
                List<List<String>> results = ArtistSongQueries.findArtistsBySong(
                        DatabaseManager.getConnection(), parameters.get(0));
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void songsByAlbumOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Songs By Album",
                Arrays.asList("Album Title", "Release Year"),
                "Enter Album Title and Release Year");
        if (parameters != null && parameters.size() == 2) {
            try {
                List<List<String>> results = AlbumSongQueries.findSongsByAlbum(
                        DatabaseManager.getConnection(),
                        parameters.get(0),  // Album Title
                        Integer.parseInt(parameters.get(1))  // Release Year
                );
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            } catch (NumberFormatException nfe) {
                DialogUtils.showErrorDialog("Release Year must be a valid number.");
            }
        }
    }

    @FXML
    public void albumByGenreOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Album by Genre",
                Arrays.asList("Genre"),
                "Enter Genre");
        if (parameters != null && parameters.size() == 1) {
            try {
                List<List<String>> results = MusicQueries.findAlbumsByGenre(
                        DatabaseManager.getConnection(),
                        parameters.get(0) // Genre
                );
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void albumByDecadeOnClick(ActionEvent actionEvent) {

        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Album by Decade",
                Arrays.asList("Decade"),
                List.of("1990" , "2000" , "2010", "2020"),
                "Select Decade");
        if (parameters != null && parameters.size() == 1) {
            try {
                List<List<String>> results = AlbumQueries.findAlbumsByDecade(
                        DatabaseManager.getConnection(),
                        parameters.get(0) // Decade
                );
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void artistByLabelOnClick(ActionEvent actionEvent) {
        List<String> parameters = DialogUtils.showParameterDialog(
                "Find Artist by Label",
                Arrays.asList("Label Name"),
                "Enter Label Name");
        if (parameters != null && parameters.size() == 1) {
            try {
                List<List<String>> results = ArtistQueries.searchArtistsByLabel(
                        DatabaseManager.getConnection(),
                        parameters.get(0) // Label Name
                );
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
        }
    }

    @FXML
    public void listAllArtistsOnClick(ActionEvent actionEvent) {
        try {
            List<List<String>> results = ArtistQueries.findAllArtists(
                    DatabaseManager.getConnection());
            populateMainTable(results);
        } catch (SQLException sqle) {
            DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
        }
    }

    @FXML
    public void genresByAlbumCountOnClick(ActionEvent actionEvent) {
        try {
            List<List<String>> results = GenreQueries.findGenresByAlbumCount(
                    DatabaseManager.getConnection());
            populateMainTable(results);
        } catch (SQLException sqle) {
            DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
        }
    }

    @FXML
    public void songsShorterThan2MinutesOnClick(ActionEvent actionEvent) {
        try {
            List<List<String>> results = SongQueries.findSongsShorterThan2Minutes(
                    DatabaseManager.getConnection());
            populateMainTable(results);
        } catch (SQLException sqle) {
            DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
        }
    }

}
