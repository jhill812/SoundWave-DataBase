package ser322group3.soundwave.queries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Artists
 */
public class ArtistQueries {
    /**
     * Gets all artists from the database for table browsing.
     */
    public static List<List<String>> findAllArtists(Connection conn) throws SQLException {
        String sql = "SELECT ArtistID, Name, Bio, EstablishedYear FROM ARTIST ORDER BY Name";
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList("Artist ID", "Name", "Bio", "Established Year");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                row.add(String.valueOf(rs.getInt("ArtistID")));
                row.add(rs.getString("Name"));
                row.add(rs.getString("Bio"));
                row.add(rs.getString("EstablishedYear"));
                results.add(row);
            }
        }

        return results;
    }
    public static List<List<String>> findArtistByName(Connection conn, String name) { return null; }
    public static boolean insertArtist(Connection conn, String name, String bio, String establishedDate) { 
        try {
            // Get the next available ArtistID
            int nextId = 1;
            String maxIdSql = "SELECT COALESCE(MAX(ArtistID), 0) + 1 FROM ARTIST";
            try (PreparedStatement maxStmt = conn.prepareStatement(maxIdSql);
                 ResultSet rs = maxStmt.executeQuery()) {
                if (rs.next()) {
                    nextId = rs.getInt(1);
                }
            }
            
            // Insert the new artist
            String sql = "INSERT INTO ARTIST (ArtistID, Name, Bio, EstablishedYear) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nextId);
                stmt.setString(2, name);
                stmt.setString(3, bio);
                stmt.setString(4, establishedDate);
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error adding artist: " + e.getMessage());
            return false;
        }
    }
    public static boolean deleteArtist(Connection conn, String name) { return false; }
    public static boolean updateArtist(Connection conn, String name, String bio, String establishedDate) { return false; }

    /**
     * Searches DB by Artist name pattern for general stats for the artist.
     * <br><b>hdathert</b>
     * @param conn Connection object to the MySQL database
     * @param namePattern name pattern for an artist, example: "nir" for "nirvana"
     * @return 2d list of the representative data.
     * The columns returned are in order: Artist Name, Bio, # of Albums, # of Songs, Established Year
     */
    public static List<List<String>> searchArtistsWithStats(Connection conn, String namePattern) throws SQLException {
        String sql = """
                SELECT a.Name AS ArtistName,
                    a.Bio AS ArtistBio,
                    (SELECT COUNT(*) FROM CREATES c WHERE c.ArtistID = a.ArtistID) AS AlbumCount,
                    (SELECT COUNT(*) FROM PERFORMS p WHERE p.ArtistID = a.ArtistID) AS SongCount,
                    a.EstablishedYear
                FROM ARTIST a
                WHERE a.Name LIKE ?
                ORDER BY a.Name
                """;
        List<List<String>> result = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Artist Name", "Biography",
                "Album Count", "Song Count",
                "Established Year");
        result.add(header);

        // set this up for wildcard searches on input.
        String nameSearch = "%" + namePattern + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nameSearch);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("ArtistName"));
                    row.add(rs.getString("ArtistBio"));
                    row.add(rs.getString("AlbumCount"));
                    row.add(rs.getString("SongCount"));
                    row.add(rs.getString("EstablishedYear"));
                    result.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error in querying Artist stats: " + sqle.getMessage());
        }

        return result;
    }

    public static List<List<String>> searchArtistsByLabel(Connection conn, String namePattern) throws SQLException {
        String sql = """
                SELECT
                    ARTIST.Name AS ArtistName,
                    COUNT(DISTINCT ALBUM.AlbumID) AS AlbumCount
                FROM ARTIST
                JOIN CREATES ON ARTIST.ArtistID = CREATES.ArtistID
                JOIN ALBUM ON CREATES.AlbumID = ALBUM.AlbumID
                JOIN PUBLISHES ON ALBUM.AlbumID = PUBLISHES.AlbumID
                JOIN LABEL ON PUBLISHES.LabelID = LABEL.LabelID
                WHERE LABEL.Name = ?
                GROUP BY ARTIST.Name
                ORDER BY AlbumCount DESC, ArtistName ASC;
                
                """;
        List<List<String>> result = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Artist Name", "AlbumCount");
        result.add(header);

        // set this up for wildcard searches on input.
        String nameSearch = "%" + namePattern + "%";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nameSearch);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("ArtistName"));
                    row.add(rs.getString("Album Count"));
                    result.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error in querying Artists: " + sqle.getMessage());
        }

        return result;
    }
}