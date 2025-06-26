package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Artist;
import ser322group3.soundwave.entities.Song;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on the Artist/Song relationship
 */
public class ArtistSongQueries {
    public static boolean addSongToArtist(Connection conn, int songId, int artistId) { return false; }
    public static boolean removeSongFromArtist(Connection conn, int songId, int artistId) { return false; }
    public static List<Song> findSongsByArtist(Connection conn, int artistId) { return null; }
    public static List<Artist> findArtistsBySong(Connection conn, int songId) { return null; }
}
