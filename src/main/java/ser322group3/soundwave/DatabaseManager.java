package ser322group3.soundwave;

import java.sql.Connection;

public class DatabaseManager {
    private static DatabaseManager instance;
    private static Connection connection;

    

    public static Connection getConnection() {
        return connection;
    }
}
