package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Song;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Songs
 */
public class SongQueries {
    public static boolean addSong(Connection conn, String title, int duration) { 
        try {
            // Get the next available SongID
            int nextId = 1;
            String maxIdSql = "SELECT COALESCE(MAX(SongID), 0) + 1 FROM SONG";
            try (PreparedStatement maxStmt = conn.prepareStatement(maxIdSql);
                 ResultSet rs = maxStmt.executeQuery()) {
                if (rs.next()) {
                    nextId = rs.getInt(1);
                }
            }
            
            // Insert the new song
            String sql = "INSERT INTO SONG (SongID, Title, Duration) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nextId);
                stmt.setString(2, title);
                stmt.setInt(3, duration);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error adding song: " + e.getMessage());
            return false;
        }
    }
    public static boolean removeSong(Connection conn, int songId) { return false; }
    public static boolean updateSong(Connection conn, int songId, String title, int duration) { return false; }

    public static Song findSong(Connection conn, String title) { return null; }

    /**
     * Gets all songs from the database for table browsing.
     * @param conn Connection object to the MySQL database
     * @return List of songs with headers: Song ID, Title, Duration
     */
    public static List<List<String>> getAllSongs(Connection conn) throws SQLException {
        String sql = "SELECT SongID, Title, Duration FROM SONG ORDER BY Title";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Song ID", "Title", "Duration (seconds)");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("SongID")));
                row.add(rs.getString("Title"));
                row.add(String.valueOf(rs.getInt("Duration")));
                results.add(row);
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error getting all songs: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Finds songs shorter than 2 minutes for existing menu functionality.
     */
    public static List<List<String>> findSongsShorterThan2Minutes(Connection conn) throws SQLException {
        String sql = "SELECT SongID, Title, Duration FROM SONG WHERE Duration < 120 ORDER BY Duration, Title";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Song ID", "Title", "Duration (seconds)");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("SongID")));
                row.add(rs.getString("Title"));
                row.add(String.valueOf(rs.getInt("Duration")));
                results.add(row);
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding songs shorter than 2 minutes: " + sqle.getMessage());
        }

        return results;
    }
}
