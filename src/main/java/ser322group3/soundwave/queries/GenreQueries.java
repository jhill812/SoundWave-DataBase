package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Genre;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on genres
 */
public class GenreQueries {
    public static boolean addGenre(Connection conn, String name, String description) { return false; }
    public static boolean removeGenre(Connection conn, int genreId, String name, String description) { return false; }
    public static boolean updateGenre(Connection conn, int genreId, String name, String description) { return false; }
    public List<Genre> findAllGenres(Connection conn) { return null; }
    public Genre findGenreByName(Connection conn, String genreName) { return null; }
}
