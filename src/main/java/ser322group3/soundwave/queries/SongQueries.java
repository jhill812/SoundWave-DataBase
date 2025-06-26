package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Song;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Songs
 */
public class SongQueries {
    public static boolean addSong(Connection conn, String title, int duration) { return false; }
    public static boolean removeSong(Connection conn, int songId) { return false; }
    public static boolean updateSong(Connection conn, int songId, String title, int duration) { return false; }
    public static List<Song> getAllSongs(Connection conn) { return null; }
    public static Song findSong(Connection conn, String title) { return null; }
}
