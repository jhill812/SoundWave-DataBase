package ser322group3.soundwave.queries;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Artists
 */
public class ArtistQueries {
    public static List<List<String>> findAllArtists(Connection conn) { return null; }
    public static List<List<String>> findArtistByName(Connection conn, String name) { return null; }
    public static boolean insertArtist(Connection conn, String name, String bio, String establishedDate) { return false; }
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
    public static List<List<String>> searchArtistsWithStats(Connection conn, String namePattern) { return null; }
}