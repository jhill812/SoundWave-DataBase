package ser322group3.soundwave.queries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Queries on the Artist/Song relationship
 */
public class ArtistSongQueries {
    public static boolean addSongToArtist(Connection conn, int songId, int artistId) { return false; }
    public static boolean removeSongFromArtist(Connection conn, int songId, int artistId) { return false; }
    /**
     * Finds all artists that performed a given song.
     * <br><b>jhill</b>
     * @param conn Connection to the database
     * @param songId ID of the song
     * @return List of lists with: Artist Name, Bio, Established Date
     */
    public static List<List<String>> findArtistsBySong(Connection conn, int songId) throws SQLException {
        String sql = """
                SELECT a.Name,
                    a.Bio,
                    a.EstablishedYear
                FROM ARTIST a
                JOIN PERFORMS p ON a.ArtistID = p.ArtistID
                WHERE p.SongID = ?
                ORDER BY a.Name
                """;

        List<List<String>> results = new ArrayList<>();
        List<String> headers = Arrays.asList("Artist Name", "Bio", "Established Year");
        results.add(headers);

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, songId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("Name"));
                    row.add(rs.getString("Bio"));
                    row.add(String.valueOf(rs.getInt("EstablishedYear")));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding artists by song: " + e.getMessage());
        }

        return results;
    }
     /**
     * Finds all songs performed by a given artist.
     * <br><b>jhill</b>
     * @param conn Connection to the database
     * @param artistId ID of the artist
     * @return List of lists with: Song Title, Duration (sec), Album Title, Release Date, Track Number
     */
    public static List<List<String>> findSongsByArtist(Connection conn, int artistId) throws SQLException {
        String sql = """
                SELECT s.Title AS SongTitle,
                    s.Duration,
                    al.Title AS AlbumTitle,
                    al.ReleaseDate,
                    c.TrackNum
                FROM SONG s
                JOIN PERFORMS p ON s.SongID = p.SongID
                LEFT JOIN CONTAINS c ON s.SongID = c.SongID
                LEFT JOIN ALBUM al ON c.AlbumID = al.AlbumID
                WHERE p.ArtistID = ?
                ORDER BY al.Title, c.TrackNum
                """;

        List<List<String>> results = new ArrayList<>();
        List<String> headers = Arrays.asList("Song Title", "Duration (sec)", "Album Title", "Release Date", "Track Number");
        results.add(headers);

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, artistId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("SongTitle"));
                    row.add(String.valueOf(rs.getInt("Duration")));
                    row.add(rs.getString("AlbumTitle"));
                    row.add(rs.getString("ReleaseDate"));
                    row.add(String.valueOf(rs.getInt("TrackNum")));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding songs by artist: " + e.getMessage());
        }

        return results;
    }
}
