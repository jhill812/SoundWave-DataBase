package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Album;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Albums
 */
public class AlbumQueries {
    public static List<Album> findAllAlbums(Connection conn) { return null; }
    public static Album findAlbumByName(Connection conn, String name) { return null; }
    public static List<Album> findAlbumsByArtist(Connection conn, String artistName) { return null; }
    public static boolean addAlbum(Connection conn, String title, String releaseDate) { return false; }
    public static boolean deleteAlbum(Connection conn, String title) { return false; }
    public static boolean updateAlbum(Connection conn, String title, String releaseDate) { return false; }
}
