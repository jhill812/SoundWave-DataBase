package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Album;
import ser322group3.soundwave.entities.Artist;
import ser322group3.soundwave.entities.Song;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * A collection of more complicated queries spanning multiple tables.
 */
public class MusicQueries {
    public static List<Album> findAlbumsWithArtists(Connection conn, String artistName) { return null; }
    public static List<Song> findSongsByGenre (Connection conn, String genreName) { return null; }
    public static List<Artist> findArtistsByLabel (Connection conn, String labelName) { return null; }
}
