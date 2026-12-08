package dz.appdist.coachhub.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Connection parameters - loaded from ServletContext in ServletContextListener
    private static String url;
    private static String user;
    private static String password;

    // Initialize connection parameters
    public static void setConnectionParams(String url, String user, String password) {
        DBConnection.url = url;
        DBConnection.user = user;
        DBConnection.password = password;
    }

    // Get a new database connection
    public static Connection getConnection() throws SQLException {
        if (url == null || user == null) {
            throw new IllegalStateException("Database connection parameters not configured. " +
                    "Call DBConnection.setConnectionParams() first.");
        }
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("MariaDB JDBC driver not found", exception);
        }
        return DriverManager.getConnection(url, user, password);
    }

    // Close a connection silently
    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                // Silent close
            }
        }
    }
}