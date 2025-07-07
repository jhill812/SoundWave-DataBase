package ser322group3.soundwave.queries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/**
 * Queries on Artists
 */
public class ArtistQueries {
    /**
     * Lists all Artists stored in the database.
     * <br><b>Implementation based on SQL query 1</b>
     * @param conn Connection object to the MySQL database
     * @return 2d list of the representative data.
     * The columns returned are in order: Artist ID, Artist Name, Bio, Established Date
     */
    public static List<List<String>> findAllArtists(Connection conn) throws SQLException {
        String sql = """
                SELECT ArtistID, Name, Bio, EstablishedYear
                FROM ARTIST
                ORDER BY Name
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Artist ID", "Artist Name", 
                "Bio", "Established Date");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(String.valueOf(rs.getInt("ArtistID")));
                    row.add(rs.getString("Name"));
                    row.add(rs.getString("Bio"));
                    row.add(rs.getString("EstablishedYear"));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding all artists: " + sqle.getMessage());
        }

        return results;
    }

    /**
     * Internal query to get Artist Names with IDs for CrUD lookups
     * @param conn Connection to the SQL database
     * @return List of Lists of ArtistIDs paired with Artist Names
     */
    public static List<List<String>> getAllArtistsWithIds(Connection conn) throws SQLException {
        String sql = """
                SELECT ArtistID, Name
                FROM ARTIST
                ORDER BY Name
                """;
        List<List<String>> results = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(String.valueOf(rs.getInt("ArtistID")));
                    row.add(rs.getString("Name"));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding all artists: " + sqle.getMessage());
        }
        return results;
    }

    /**
     * Inserts a new artist into the DB. <br><b>hdathert</b>
     * @param conn Connection object for the database
     * @param name New Artist Name
     * @param bio New Artist Bio
     * @param establishedYear New Artist Starting Year
     * @return True if success, false if not, gauged by rows changed
     */
    public static boolean insertArtist(Connection conn, String name, String bio, String establishedYear) throws SQLException {
        String sql = """
                INSERT INTO ARTIST (Name, Bio, EstablishedYear)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, bio);
            stmt.setString(3, establishedYear);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new SQLException("Error inserting artist: " + e.getMessage());
        }
    }

    /**
     * Deletes an Artist from the database by ID.
     * <br><b>Jonathon Hill</b>
     * @param conn Connection object to the MySQL database
     * @param id ID of the Artist to delete
     * @return true if the artist was deleted, false if not found
     * @throws SQLException if a DB error occurs
     */
    public static boolean deleteArtist(Connection conn, int id) throws SQLException {
        String sql = """
                DELETE FROM ARTIST
                WHERE ArtistID = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new SQLException("Error deleting artist: " + e.getMessage());
        }
    }

    /**
     * Updates an Artist's Bio field based on ArtistID.
     * <br><b>hdathert</b>
     * @param conn Connection to database
     * @param id ArtistID to target
     * @param bio Biography to update with
     * @return true if successful or false if no rows impacted (ID not found)
     */
    public static boolean updateArtistBio(Connection conn, int id, String bio) throws SQLException {
        String sql = """
                UPDATE ARTIST
                SET Bio = ?
                WHERE ArtistID = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, bio);
            stmt.setInt(2, id);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Error updating artist bio: " + sqle.getMessage());
        }
    }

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