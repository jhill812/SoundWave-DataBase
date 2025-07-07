package ser322group3.soundwave.queries;

import ser322group3.soundwave.util.DurationConverter;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A collection of more complicated queries spanning multiple tables.
 */
public class MusicQueries {
    /**
     * Unimplemented, used as example!!! Find albums from a specific artist.
     * @param conn Connection object to the MySQL database
     * @param artistName Name of the artist.
     * @return null
     */
    public static List<List<String>> findAlbumsWithArtists(Connection conn, String artistName) throws SQLException { return null; }

    /**
     * Query the database for songs by genre.
     * <br><b>hdathert</b>
     * @param conn Connection object to the MySQL database
     * @param genreName Name of the genre
     * @return 2d list of the representative data.
     * The columns returned are in order: Song Title, Artist Name, Album Title, Duration, Release Date.
     */
    public static List<List<String>> findSongsByGenre (Connection conn, String genreName) throws SQLException {
        String sql = """
                SELECT s.Title AS SongTitle, a.Name AS ArtistName, al.Title AS AlbumName, s.Duration, al.ReleaseDate
                FROM SONG s
                JOIN PERFORMS p ON s.SongID = p.SongID
                JOIN ARTIST a ON p.ArtistID = a.ArtistID
                JOIN CONTAINS c ON s.SongID = c.SongID
                JOIN ALBUM al ON c.AlbumID = al.AlbumID
                JOIN BELONGS_TO bt ON al.AlbumID = bt.AlbumID
                JOIN GENRE g ON bt.GenreID = g.GenreID
                WHERE g.Name LIKE ?
                ORDER BY a.Name, al.Title, c.TrackNum
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Title", "Artist Name",
                "Album Name", "Duration",
                "Release Date");
        results.add(header);

        // Adding wildcards for search flexibility
        String searchGenre = "%" + genreName + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql);) {
            stmt.setString(1, searchGenre);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("Title"));
                    row.add(rs.getString("ArtistName"));
                    row.add(rs.getString("AlbumName"));
                    row.add(DurationConverter.convert(rs.getInt("Duration")));
                    row.add(rs.getString("ReleaseDate"));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding songs by genre: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Queries the database for albums from a particular Label.
     * <br><b>hdathert</b>
     * @param conn Connection object to the MySQL database
     * @param labelName Name of the Label
     * @return 2d list of the representative data.
     * The columns returned are in order: Album Title, Artist Name, Release Date, # of Tracks, Label Name
     */
    public static List<List<String>> findAlbumsByLabel(Connection conn, String labelName) throws SQLException {
        String sql = """
                SELECT al.Title AS AlbumTitle,
                    a.Name AS ArtistName,
                    al.ReleaseDate,
                    COUNT(c.SongID) AS TrackCount,
                    l.Name AS LabelName
                FROM ALBUM al
                JOIN CREATES cr ON al.AlbumID = cr.AlbumID
                JOIN ARTIST a ON cr.ArtistID = a.ArtistID
                JOIN PUBLISHES p ON al.AlbumID = p.AlbumID
                JOIN LABEL l ON p.LabelID = l.LabelID
                LEFT JOIN CONTAINS c ON al.AlbumID = c.AlbumID
                WHERE l.Name LIKE ?
                GROUP BY al.AlbumID, al.Title, a.Name, al.ReleaseDate, l.Name
                ORDER BY a.Name, al.Title
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Album Title", "Artist Name",
                "Release Date", "Track Count",
                "Label Name");
        results.add(header);

        // insert wildcards for search flexibility
        String nameSearch = "%" + labelName + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql);) {
            stmt.setString(1, nameSearch);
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
            throw new SQLException("Error finding albums by label: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Queries the database for albums from a particular Label.
     * <br><b>zschaadt</b>
     * @param conn Connection object to the MySQL database
     * @param genre Name of the Genre
     * @return 2d list of the representative data.
     * The columns returned are in order: Album Title, Artist Name, Release Date, # of Tracks, Label Name
     */
    public static List<List<String>> findAlbumsByGenre(Connection conn, String genre) throws SQLException {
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
                JOIN BELONGS_TO ON ALBUM.AlbumID = BELONGS_TO.AlbumID
                JOIN GENRE ON BELONGS_TO.GenreID = GENRE.GenreID
                WHERE GENRE.Name = ?
                GROUP BY ALBUM.AlbumID, ALBUM.Title, ARTIST.Name, ALBUM.ReleaseDate, LABEL.Name;
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Album Title", "Artist Name",
                "Release Date", "Track Count",
                "Label Name");
        results.add(header);

        // insert wildcards for search flexibility
        String nameSearch = "%" + genre + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql);) {
            stmt.setString(1, nameSearch);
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
            throw new SQLException("Error finding albums by genre: " + sqle.getMessage());
        }

        return results;
    }
}
