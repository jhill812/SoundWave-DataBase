package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Genre;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on genres
 */
public class GenreQueries {
    public static boolean addGenre(Connection conn, String name, String description) { 
        try {
            // Get the next available GenreID
            int nextId = 1;
            String maxIdSql = "SELECT COALESCE(MAX(GenreID), 0) + 1 FROM GENRE";
            try (PreparedStatement maxStmt = conn.prepareStatement(maxIdSql);
                 ResultSet rs = maxStmt.executeQuery()) {
                if (rs.next()) {
                    nextId = rs.getInt(1);
                }
            }
            
            // Insert the new genre
            String sql = "INSERT INTO GENRE (GenreID, Name, Description) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nextId);
                stmt.setString(2, name);
                stmt.setString(3, description);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error adding genre: " + e.getMessage());
            return false;
        }
    }
    public static boolean removeGenre(Connection conn, int genreId, String name, String description) { return false; }
    public static boolean updateGenre(Connection conn, int genreId, String name, String description) { return false; }
    public List<Genre> findAllGenres(Connection conn) { return null; }
    public Genre findGenreByName(Connection conn, String genreName) { return null; }

    /**
     * Gets all genres from the database for table browsing.
     * @param conn Connection object to the MySQL database
     * @return List of genres with headers: Genre ID, Name, Description
     */
    public static List<List<String>> getAllGenres(Connection conn) throws SQLException {
        String sql = "SELECT GenreID, Name, Description FROM GENRE ORDER BY Name";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Genre ID", "Name", "Description");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("GenreID")));
                row.add(rs.getString("Name"));
                row.add(rs.getString("Description"));
                results.add(row);
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error getting all genres: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Finds genres by album count for existing menu functionality.
     * @param conn Connection object to the MySQL database
     * @return List of genres with headers: Genre Name, Album Count
     */
    public static List<List<String>> findGenresByAlbumCount(Connection conn) throws SQLException {
        String sql = """
            SELECT g.Name, COUNT(DISTINCT a.AlbumID) as AlbumCount
            FROM GENRE g
            LEFT JOIN CLASSIFIES c ON g.GenreID = c.GenreID
            LEFT JOIN ALBUM a ON c.AlbumID = a.AlbumID
            GROUP BY g.GenreID, g.Name
            ORDER BY AlbumCount DESC, g.Name
            """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Genre Name", "Album Count");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(rs.getString("Name"));
                row.add(String.valueOf(rs.getInt("AlbumCount")));
                results.add(row);
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding genres by album count: " + sqle.getMessage());
        }

        return results;
    }
}
