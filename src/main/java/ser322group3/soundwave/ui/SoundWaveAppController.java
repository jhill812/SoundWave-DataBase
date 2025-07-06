package ser322group3.soundwave.ui;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Button;
import ser322group3.soundwave.DatabaseManager;
import ser322group3.soundwave.queries.*;

import java.net.URL;
import java.util.ResourceBundle;

public class SoundWaveAppController implements Initializable {
    @FXML
    private TableView<List<String>> mainTable;
    
    @FXML
    private ComboBox<String> tableSelector;
    
    @FXML
    private Button insertButton;
    
    private boolean viewingMainTable = true;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize the table selector with available tables
        ObservableList<String> tableOptions = FXCollections.observableArrayList(
            "Albums", "Artists", "Songs", "Genres", "Labels"
        );
        tableSelector.setItems(tableOptions);
        tableSelector.setValue("Albums");
        
        // Load Albums table by default if database connection is available
        if (DatabaseManager.isConnected()) {
            loadTableData("Albums");
        }
    }

    @FXML
    public void onTableSelectionChange(ActionEvent actionEvent) {
        String selectedTable = tableSelector.getValue();
        if (selectedTable != null) {
            viewingMainTable = true;
            insertButton.setVisible(true);
            loadTableData(selectedTable);
        }
    }

    @FXML
    public void onInsertButtonClick(ActionEvent actionEvent) {
        String selectedTable = tableSelector.getValue();
        if (selectedTable == null || !viewingMainTable) return;
        
        try {
            boolean success = switch (selectedTable) {
                case "Albums" -> showInsertAlbumDialog();
                case "Artists" -> showInsertArtistDialog();
                case "Songs" -> showInsertSongDialog();
                case "Genres" -> showInsertGenreDialog();
                case "Labels" -> showInsertLabelDialog();
                default -> false;
            };
            
            if (success) {
                loadTableData(selectedTable); // Refresh the table
            }
        } catch (Exception e) {
            DialogUtils.showErrorDialog("Error inserting record: " + e.getMessage());
        }
    }

    private boolean showInsertAlbumDialog() throws SQLException {
        List<String> parameters = DialogUtils.showParameterDialog(
            "Insert New Album",
            Arrays.asList("Title", "Release Date (YYYY-MM-DD)"),
            "Enter album details");
        
        if (parameters != null && parameters.size() == 2) {
            return AlbumQueries.addAlbum(DatabaseManager.getConnection(), 
                parameters.get(0), parameters.get(1));
        }
        return false;
    }

    private boolean showInsertArtistDialog() throws SQLException {
        List<String> parameters = DialogUtils.showParameterDialog(
            "Insert New Artist",
            Arrays.asList("Name", "Bio", "Established Year"),
            "Enter artist details");
        
        if (parameters != null && parameters.size() == 3) {
            return ArtistQueries.insertArtist(DatabaseManager.getConnection(), 
                parameters.get(0), parameters.get(1), parameters.get(2));
        }
        return false;
    }

    private boolean showInsertSongDialog() throws SQLException {
        List<String> parameters = DialogUtils.showParameterDialog(
            "Insert New Song",
            Arrays.asList("Title", "Duration (seconds)"),
            "Enter song details");
        
        if (parameters != null && parameters.size() == 2) {
            try {
                int duration = Integer.parseInt(parameters.get(1));
                return SongQueries.addSong(DatabaseManager.getConnection(), 
                    parameters.get(0), duration);
            } catch (NumberFormatException e) {
                DialogUtils.showErrorDialog("Duration must be a valid number.");
                return false;
            }
        }
        return false;
    }

    private boolean showInsertGenreDialog() throws SQLException {
        List<String> parameters = DialogUtils.showParameterDialog(
            "Insert New Genre",
            Arrays.asList("Name", "Description"),
            "Enter genre details");
        
        if (parameters != null && parameters.size() == 2) {
            return GenreQueries.addGenre(DatabaseManager.getConnection(), 
                parameters.get(0), parameters.get(1));
        }
        return false;
    }

    private boolean showInsertLabelDialog() throws SQLException {
        List<String> parameters = DialogUtils.showParameterDialog(
            "Insert New Label",
            Arrays.asList("Name", "Country", "Founded Year"),
            "Enter label details");
        
        if (parameters != null && parameters.size() == 3) {
            try {
                int foundedYear = Integer.parseInt(parameters.get(2));
                return LabelQueries.addLabel(DatabaseManager.getConnection(), 
                    parameters.get(0), parameters.get(1), foundedYear);
            } catch (NumberFormatException e) {
                DialogUtils.showErrorDialog("Founded Year must be a valid number.");
                return false;
            }
        }
        return false;
    }

    private void loadTableData(String tableName) {
        if (!DatabaseManager.isConnected()) {
            DialogUtils.showErrorDialog("Database connection is not available.");
            return;
        }
        
        try {
            List<List<String>> results = switch (tableName) {
                case "Albums" -> getAllAlbums();
                case "Artists" -> getAllArtists();
                case "Songs" -> getAllSongs();
                case "Genres" -> getAllGenres();
                case "Labels" -> getAllLabels();
                default -> null;
            };
            
            if (results != null) {
                populateMainTable(results);
            }
        } catch (SQLException e) {
            DialogUtils.showErrorDialog("Error loading " + tableName + " data: " + e.getMessage());
        }
    }

    private List<List<String>> getAllAlbums() throws SQLException {
        return AlbumQueries.getAllAlbums(DatabaseManager.getConnection());
    }

    private List<List<String>> getAllArtists() throws SQLException {
        return ArtistQueries.findAllArtists(DatabaseManager.getConnection());
    }

    private List<List<String>> getAllSongs() throws SQLException {
        return SongQueries.getAllSongs(DatabaseManager.getConnection());
    }

    private List<List<String>> getAllGenres() throws SQLException {
        return GenreQueries.getAllGenres(DatabaseManager.getConnection());
    }

    private List<List<String>> getAllLabels() throws SQLException {
        return LabelQueries.getAllLabels(DatabaseManager.getConnection());
    }

    @FXML
    public void onLogoutClick(ActionEvent actionEvent) {
        // this needs to do three things:
        //  1. it needs to close the database connection
        //  2. it needs to close the current window
        //  3. it needs to open the login dialog
    }
    
    @FXML
    public void onQuitClick(ActionEvent actionEvent) {
        Platform.exit();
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
                populateMainTable(results);
            } catch (SQLException sqle) {
                DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
            }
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
                viewingMainTable = false;
                insertButton.setVisible(false);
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
            viewingMainTable = false;
            insertButton.setVisible(false);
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
            viewingMainTable = false;
            insertButton.setVisible(false);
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
            viewingMainTable = false;
            insertButton.setVisible(false);
            populateMainTable(results);
        } catch (SQLException sqle) {
            DialogUtils.showErrorDialog("SQL Error: " + sqle.getMessage());
        }
    }

}
