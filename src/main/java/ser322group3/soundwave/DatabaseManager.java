package ser322group3.soundwave;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Threaded singleton Connection Manager for MySQL database access.
 */
public class DatabaseManager {
    private static volatile Connection connection = null;
    private static volatile boolean connected = false;
    private static String lastError = "";

    private DatabaseManager() {
        // private constructor to prevent instantiation
    }

    /**
     * Starts a new thread to establish a database connection.
     * @param url JDBC URL (e.g., jdbc:mysql://localhost:3306/soundwave)
     * @param username DB username
     * @param password DB password
     * @return true if thread started (not necessarily connected yet)
     */
    public static boolean initialize(String url, String username, String password) {
            final AtomicBoolean result = new AtomicBoolean(false);

            Thread connectionThread = new Thread(() -> {
                try {
                    connection = DriverManager.getConnection(url, username, password);
                    if (connection != null && !connection.isClosed()) {
                        connected = true;
                        lastError = "";
                        result.set(true);
                        System.out.println("Connected to database.");
                    } else {
                        connected = false;
                        lastError = "Connection is null or closed.";
                    }
                } catch (SQLException e) {
                    connected = false;
                    lastError = e.getMessage();
                    connection = null;
                    System.err.println("Connection failed: " + lastError);
                }
            });

            connectionThread.setDaemon(true);
            connectionThread.start();

            try {
                connectionThread.join();  //wait here until thread finishes
            } catch (InterruptedException e) {
                connected = false;
                lastError = "Connection attempt interrupted.";
            }

            return result.get();
    }

    public static String getLastError() {
        return lastError;
    }

    public static Connection getConnection() {
        return connection;
    }

    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && connected;
        } catch (SQLException e) {
            return false;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connected = false;
            }
        } catch (SQLException e) {
            System.err.println("Error while closing DB connection: " + e.getMessage());
        }
    }
}
