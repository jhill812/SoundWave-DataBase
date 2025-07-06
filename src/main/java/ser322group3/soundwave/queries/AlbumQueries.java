package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Album;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Albums
 */
public class AlbumQueries {
    public static List<Album> findAllAlbums(Connection conn) { return null; }
    public static Album findAlbumByName(Connection conn, String name) { return null; }
    public static List<Album> findAlbumsByArtist(Connection conn, String artistName) { return null; }
    public static boolean addAlbum(Connection conn, String title, String releaseDate) { 
        try {
            // Get the next available AlbumID
            int nextId = 1;
            String maxIdSql = "SELECT COALESCE(MAX(AlbumID), 0) + 1 FROM ALBUM";
            try (PreparedStatement maxStmt = conn.prepareStatement(maxIdSql);
                 ResultSet rs = maxStmt.executeQuery()) {
                if (rs.next()) {
                    nextId = rs.getInt(1);
                }
            }
            
            // Insert the new album
            String sql = "INSERT INTO ALBUM (AlbumID, Title, ReleaseDate) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nextId);
                stmt.setString(2, title);
                stmt.setString(3, releaseDate);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error adding album: " + e.getMessage());
            return false;
        }
    }
    public static boolean deleteAlbum(Connection conn, String title) { return false; }
    public static boolean updateAlbum(Connection conn, String title, String releaseDate) { return false; }

    /**
     * Queries the database for albums from a decade.
     * <br><b>zschaadt</b>
     * @param conn Connection object to the MySQL database
     * @param decade Name of the Label
     * @return 2d list of the representative data.
     * The columns returned are in order: Album Title, Artist Name, Release Date, # of Tracks, Label Name
     */
    public static List<List<String>> findAlbumsByDecade(Connection conn, String decade) throws SQLException {
        String sql = """
                SELECT
                    ALBUM.Title AS AlbumTitle,
                    ARTIST.Name AS ArtistName,
                    ALBUM.ReleaseDate,
                    COUNT(CONTAINS.SongID) AS TrackCount,
                    LABEL.Name AS LabelName
                FROM ALBUM
                JOIN CREATES ON ALBUM.AlbumID = CREATES.AlbumID
                JOIN ARTIST ON CREATES.ArtistID = ARTIST.ArtistID
                JOIN CONTAINS ON ALBUM.AlbumID = CONTAINS.AlbumID
                JOIN PUBLISHES ON ALBUM.AlbumID = PUBLISHES.AlbumID
                JOIN LABEL ON PUBLISHES.LabelID = LABEL.LabelID
                WHERE
                    CAST(STRFTIME('%Y', ALBUM.ReleaseDate) AS INTEGER) BETWEEN ? AND ?
                GROUP BY ALBUM.AlbumID, ALBUM.Title, ARTIST.Name, ALBUM.ReleaseDate, LABEL.Name;
                
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Album Title", "Artist Name",
                "Release Date", "Track Count",
                "Label Name");
        results.add(header);

        int startYear = Integer.parseInt(decade);
        int endYear = startYear + 9;

        try (PreparedStatement stmt = conn.prepareStatement(sql);) {
            stmt.setInt(1, startYear);
            stmt.setInt(2, endYear);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("AlbumTitle"));
                    row.add(rs.getString("ArtistName"));
                    row.add(rs.getString("ReleaseDate"));
                    row.add(rs.getString("TrackCount"));
                    row.add(rs.getString("LabelName"));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding albums by decade: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Gets all albums from the database for table browsing.
     */
    public static List<List<String>> getAllAlbums(Connection conn) throws SQLException {
        String sql = "SELECT AlbumID, Title, ReleaseDate FROM ALBUM ORDER BY Title";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Album ID", "Title", "Release Date");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("AlbumID")));
                row.add(rs.getString("Title"));
                row.add(rs.getString("ReleaseDate"));
                results.add(row);
            }
        }

        return results;
    }
}
