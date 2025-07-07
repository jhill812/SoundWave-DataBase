package ser322group3.soundwave.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseRemover {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: DatabaseRemover <username> <password>");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        try {
            deleteDatabase(username, password);
            System.out.println("\t>> Database deletion successful!");
        } catch (Exception e) {
            System.err.println("\t!!\tDatabase Deletion Failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void deleteDatabase(String username, String password) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", username);
        props.setProperty("password", password);
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("useSSL", "false");

        System.out.println("\t>> Try deleting database...");
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", props);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP DATABASE IF EXISTS soundwave");
        }
    }
}
