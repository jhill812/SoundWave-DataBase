package ser322group3.soundwave.queries;

import ser322group3.soundwave.entities.Label;

import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;

/**
 * Queries on Labels
 */
public class LabelQueries {
    public static boolean addLabel(Connection conn, String name, String Country, int foundedYear) { return false; }
    public static boolean removeLabel(Connection conn, int labelId, String name, String Country, int foundedYear) { return false; }
    public static boolean updateLabel(Connection conn, int labelId, String name, String Country, int foundedYear) { return false; }
    public List<Label> findAllLabels(Connection conn) { return null; }
    public Label findLabelByName(Connection conn, String labelName) { return null; }
}
