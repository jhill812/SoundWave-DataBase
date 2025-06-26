package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Artist;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Artists
 */
public class ArtistQueries {
    public static List<Artist> findAllArtists(Connection conn) { return null; }
    public static List<Artist> findArtistByName(Connection conn, String name) { return null; }
    public static boolean insertArtist(Connection conn, String name, String bio, String establishedDate) { return false; }
    public static boolean deleteArtist(Connection conn, String name) { return false; }
    public static boolean updateArtist(Connection conn, String name, String bio, String establishedDate) { return false; }
}