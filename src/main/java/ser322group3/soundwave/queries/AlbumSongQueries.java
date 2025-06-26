package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.AlbumSong;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on the Album/Song relationship
 */
public class AlbumSongQueries {
    public static boolean addSongToAlbum(Connection conn, int albumId, int songId, int trackNum) { return false; }
    public static boolean removeSongFromAlbum(Connection conn, int albumId, int songId) { return false; }
    public static boolean updateTrackNumber(Connection conn, int songId, int albumId, int trackNumber) { return false; }
    public static List<AlbumSong> findSongsByAlbum(Connection conn, String albumName) { return null; }
}
