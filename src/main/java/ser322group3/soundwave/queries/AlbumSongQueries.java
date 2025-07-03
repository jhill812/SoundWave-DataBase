package ser322group3.soundwave.queries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Queries on the Album/Song relationship
 */
public class AlbumSongQueries {
    public static boolean addSongToAlbum(Connection conn, int albumId, int songId, int trackNum) { return false; }
    public static boolean removeSongFromAlbum(Connection conn, int albumId, int songId) { return false; }
    public static boolean updateTrackNumber(Connection conn, int songId, int albumId, int trackNumber) { return false; }
    
    /**
     * Finds all songs on a given album using album title and release year.
     * <br><b>jhill</b>
     * @param conn Connection to the database
     * @param albumTitle The title (or partial title) of the album
     * @param releaseYear The release year of the album
     * @return List of lists with: Song Title, Duration (sec), Track Number, Album Title, Release Date
     */
    public static List<List<String>> findSongsByAlbum(Connection conn, String albumTitle, int releaseYear) throws SQLException {
        String sql = """
                SELECT s.Title AS SongTitle,
                    s.Duration,
                    c.TrackNum,
                    al.Title AS AlbumTitle,
                    al.ReleaseDate
                FROM CONTAINS c
                JOIN SONG s ON c.SongID = s.SongID
                JOIN ALBUM al ON c.AlbumID = al.AlbumID
                WHERE al.Title LIKE ? AND YEAR(al.ReleaseDate) = ?
                ORDER BY c.TrackNum
                """;

        List<List<String>> results = new ArrayList<>();
        List<String> headers = Arrays.asList("Song Title", "Duration (sec)", "Track Number", "Album Title", "Release Date");
        results.add(headers);

        String titleSearch = "%" + albumTitle + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, titleSearch);
            stmt.setInt(2, releaseYear);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("SongTitle"));
                    row.add(String.valueOf(rs.getInt("Duration")));
                    row.add(String.valueOf(rs.getInt("TrackNum")));
                    row.add(rs.getString("AlbumTitle"));
                    row.add(rs.getString("ReleaseDate"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding songs by album: " + e.getMessage());
        }

        return results;
    }
}
