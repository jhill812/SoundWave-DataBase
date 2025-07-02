package ser322group3.soundwave;

import java.sql.Connection;

public class DatabaseManager {
    private static Connection connection;

    // run this as a thread? seems like the right idea- maintains the connection while the program is active.

    public static Connection getConnection() {
        return connection;
    }
}
