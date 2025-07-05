package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Label;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Labels
 */
public class LabelQueries {
    public static boolean addLabel(Connection conn, String name, String Country, int foundedYear) { return false; }
    public static boolean removeLabel(Connection conn, int labelId, String name, String Country, int foundedYear) { return false; }
    public static boolean updateLabel(Connection conn, int labelId, String name, String Country, int foundedYear) { return false; }
    public List<Label> findAllLabels(Connection conn) { return null; }
    public Label findLabelByName(Connection conn, String labelName) { return null; }

    /**
     * Gets all labels from the database for table browsing.
     */
    public static List<List<String>> getAllLabels(Connection conn) throws SQLException {
        String sql = "SELECT LabelID, Name, Country, FoundedYear FROM LABEL ORDER BY Name";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Label ID", "Name", "Country", "Founded Year");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("LabelID")));
                row.add(rs.getString("Name"));
                row.add(rs.getString("Country"));
                row.add(String.valueOf(rs.getInt("FoundedYear")));
                results.add(row);
            }
        }

        return results;
    }
}
