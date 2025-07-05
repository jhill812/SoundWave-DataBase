package ser322group3.soundwave;

import ser322group3.soundwave.ui.DialogUtils;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseManager {
    private static Connection connection;

    /**
     * Initializes the database connection with the given credentials object
     * @param credentials DatabaseCredentials object containing connection info
     * @throws SQLException if connection fails
     */
    public static void initialize(DialogUtils.DatabaseCredentials credentials) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", credentials.username);
        props.setProperty("password", credentials.password);
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("useSSL", "false");
        
        connection = DriverManager.getConnection(credentials.getJdbcUrl(), props);
    }

    public static Connection getConnection() {
        return connection;
    }

    /**
     * Closes the database connection
     */
    public static void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Checks if the database connection is available
     */
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
