package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Album;
import ser322group3.soundwave.entities.Artist;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on the Artist/Album relationship
 */
public class ArtistAlbumQueries {
    public static boolean addArtistToAlbum(Connection conn, int artistId, int albumId) { return false; }
    public static boolean removeArtistFromAlbum(Connection conn, int artistId, int albumId) { return false; }
    public static List<Album> findAlbumsByArtist(Connection conn, int artistId) { return null; }
    public static List<Artist> findArtistsByAlbum(Connection conn, int albumId) { return null; }
}
