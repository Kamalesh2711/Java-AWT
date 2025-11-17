import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.File;

public class DatabaseConnection {
    private static final String CONFIG_FILE = "config.properties"; // expected in project root

    private static Properties loadProperties() {
        Properties props = new Properties();
        // sensible defaults (you should override in config.properties)
        props.setProperty("url", "jdbc:mysql://localhost:3306/house_renting_system");
        props.setProperty("user", "root");
        props.setProperty("password", "1234");
        props.setProperty("useSSL", "false");
        props.setProperty("autoReconnect", "true");

        File config = new File(CONFIG_FILE);
        if (config.exists()) {
            try (InputStream in = new FileInputStream(config)) {
                props.load(in);
            } catch (Exception e) {
                System.err.println("Warning: failed to read " + CONFIG_FILE + ": " + e.getMessage());
            }
        } else {
            System.err.println("Notice: " + CONFIG_FILE + " not found. Using built-in defaults. Please create config.properties to set DB credentials.");
        }

        return props;
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String url = props.getProperty("url");
        String user = props.getProperty("user");
        String password = props.getProperty("password");

        try {
            // Try to load the MySQL driver class with informative message
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException cnfe) {
                System.err.println("MySQL JDBC driver not found on classpath. Please add the MySQL Connector/J jar to the lib/ directory and include it on the classpath when running.");
                throw new SQLException("MySQL JDBC Driver not found", cnfe);
            }

            Properties connProps = new Properties();
            connProps.setProperty("user", user == null ? "" : user);
            connProps.setProperty("password", password == null ? "" : password);
            connProps.setProperty("useSSL", props.getProperty("useSSL", "false"));
            connProps.setProperty("autoReconnect", props.getProperty("autoReconnect", "true"));

            return DriverManager.getConnection(url, connProps);
        } catch (SQLException e) {
            System.err.println("Failed to get DB connection: " + e.getMessage());
            throw e;
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}