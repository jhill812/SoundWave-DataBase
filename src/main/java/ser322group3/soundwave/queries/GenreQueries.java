package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Genre;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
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
    
    /**
     * Finds the genres with the most albums, ordered by album count.
     * <br><b>Implementation based on SQL query 6</b>
     * @param conn Connection object to the MySQL database
     * @return 2d list of the representative data.
     * The columns returned are in order: Genre Name, Description, Album Count
     */
    public static List<List<String>> findGenresByAlbumCount(Connection conn) throws SQLException {
        String sql = """
                SELECT GENRE.Name, GENRE.Description, COUNT(BELONGS_TO.AlbumID) as AlbumCount
                FROM GENRE
                JOIN BELONGS_TO ON GENRE.GenreID = BELONGS_TO.GenreID
                GROUP BY GENRE.GenreID, GENRE.Name, GENRE.Description
                ORDER BY AlbumCount DESC
                """;
        List<List<String>> results = new ArrayList<>();
        List<String> header = Arrays.asList(
                "Genre Name", "Description", "Album Count");
        results.add(header);

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("Name"));
                    row.add(rs.getString("Description"));
                    row.add(String.valueOf(rs.getInt("AlbumCount")));
                    results.add(row);
                }
            }
        } catch (SQLException sqle) {
            throw new SQLException("Error finding genres by album count: " + sqle.getMessage());
        }

        return results;
    }
}
