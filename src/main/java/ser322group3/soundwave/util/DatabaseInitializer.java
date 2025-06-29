package ser322group3.soundwave.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Utility class to initialize the Soundwave database
 * Usage: java DatabaseInitializer <username> <password>
 */
public class DatabaseInitializer {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: DatabaseInitializer <username> <password>");
            System.exit(1);
        }

        String username = args[0];
        String password = args[1];

        try {
            initializeDatabase(username, password);
            System.out.println("\t>> Database initialization successful!");
        } catch (Exception e) {
            System.err.println("\t!!\tDatabase initialization failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void initializeDatabase(String username, String password) throws SQLException, IOException {
        // setup connection
        Properties props = new Properties();
        props.setProperty("user", username);
        props.setProperty("password", password);
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("useSSL", "false");

        // create DB
        System.out.println("Step 1: Creating Database...");
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", props);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP DATABASE IF EXISTS soundwave");
            stmt.execute("CREATE DATABASE IF NOT EXISTS soundwave");
        }

        // create and populate database
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/soundwave", props)) {
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {
                // create tables
                System.out.println("Step 2: Creating Tables...");
                String createSQL = Files.readString(Paths.get("sql/soundwave_group3_create.sql"));
                executeMultipleStatements(stmt, createSQL);
                System.out.println("\t>> Tables created successfully");

                // populate tables
                System.out.println("Step 3: Populating tables...");
                String insertSQL = Files.readString(Paths.get("sql/soundwave_group3_insert.sql"));
                executeMultipleStatements(stmt, insertSQL);
                System.out.println("\t>> Data inserted successfully");

                // commit the changes to the DB
                conn.commit();
                System.out.println("\t>> All changes committed successfully");

            } catch (SQLException | IOException e) {
                // roll back on any error
                System.err.println("\t!!\tError detected turning table creation or population. Rolling back...");
                conn.rollback();
                throw e;
            }
        }
    }

    private static void executeMultipleStatements(Statement stmt, String sql) throws SQLException {
        // Remove block comments (with DOTALL flag to handle multiline comments)
        String cleanedSQL = sql.replaceAll("(?s)/\\*.*?\\*/", "");

        // remove line comments
        String[] lines = cleanedSQL.split("\\n");
        StringBuilder result = new StringBuilder();

        for (String line : lines) {
            // Find the position of -- comment
            int commentPos = line.indexOf("--");
            if (commentPos >= 0) {
                // Take only the part before the comment
                line = line.substring(0, commentPos);
            }
            result.append(line).append(" ");
        }

        // Now split on semicolons
        String[] statements = result.toString().split(";");

        int executedCount = 0;
        for (String statement : statements) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                try {
                    stmt.execute(trimmed);
                    executedCount++;
                } catch (SQLException e) {
                    System.err.println("\t!!\tFailed: " + e.getMessage());
                    System.err.println("\tFull statement was: " + trimmed);
                    throw e;
                }
            }
        }
        System.out.println("Total statements executed: " + executedCount);
    }
}
