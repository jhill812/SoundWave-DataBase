package ser322group3.soundwave.queries;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Songs
 */
public class SongQueries {
    /**
     * Finds all songs shorter than 2 minutes.
     * <br><b>Implementation based on SQL query 10</b>
     * @param conn Connection object to the MySQL database
     * @return 2d list of the representative data.
     * The columns returned are in order: Song Title, Duration (sec), Duration (min), Album Title, Artist Name
     */
    public static List<List<String>> findSongsShorterThan2Minutes(Connection conn) throws SQLException {
        String sql = """
                SELECT SONG.Title as SongTitle,
                    SONG.Duration as DurationSeconds,
                    ROUND(SONG.Duration / 60.0, 2) as DurationMinutes,
                    ALBUM.Title as AlbumTitle,
                    ARTIST.Name as ArtistName
                FROM SONG
                JOIN CONTAINS ON SONG.SongID = CONTAINS.SongID
                JOIN ALBUM ON CONTAINS.AlbumID = ALBUM.AlbumID
                JOIN CREATES ON ALBUM.AlbumID = CREATES.AlbumID
                JOIN ARTIST ON CREATES.ArtistID = ARTIST.ArtistID
                WHERE SONG.Duration < 120
                ORDER BY SONG.Duration ASC
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Song Title", "Duration (sec)", "Duration (min)", 
                "Album Title", "Artist Name");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("SongTitle"));
                    row.add(String.valueOf(rs.getInt("DurationSeconds")));
                    row.add(String.valueOf(rs.getDouble("DurationMinutes")));
                    row.add(rs.getString("AlbumTitle"));
                    row.add(rs.getString("ArtistName"));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding songs shorter than 2 minutes: " + sqle.getMessage());
        }

        return results;
    }
}
