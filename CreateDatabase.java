import java.sql.*;
import java.io.*;
import java.util.Scanner;

public class CreateDatabase {
    public static void main(String[] args) {
        System.out.println("Starting database creation...");
        
        // First try to create the database
        try {
            // Use default MySQL connection first (without database name)
            String baseUrl = "jdbc:mysql://localhost:3306";
            java.util.Properties props = new java.util.Properties();
            props.load(new FileInputStream("config.properties"));
            String user = props.getProperty("user");
            String password = props.getProperty("password");
            
            // Create database if it doesn't exist
            try (Connection conn = DriverManager.getConnection(baseUrl, user, password)) {
                System.out.println("Connected to MySQL server successfully.");
                
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS house_renting_system");
                System.out.println("Database 'house_renting_system' created or already exists.");
            }
            
            // Now connect to our database and create tables
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/house_renting_system", user, password)) {
                System.out.println("Connected to house_renting_system database.");
                
                // Read SQL file
                File sqlFile = new File("create_database.sql");
                Scanner scanner = new Scanner(sqlFile).useDelimiter(";");
                
                Statement stmt = conn.createStatement();
                
                // Execute each SQL statement
                while (scanner.hasNext()) {
                    String sql = scanner.next().trim();
                    if (!sql.isEmpty() && !sql.startsWith("--") && !sql.startsWith("CREATE DATABASE") && !sql.startsWith("USE")) {
                        stmt.executeUpdate(sql);
                        System.out.println("Executed SQL: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                    }
                }
                
                System.out.println("Database and tables created successfully!");
                
                // Verify tables exist by querying them
                try (ResultSet rs = conn.getMetaData().getTables(null, null, "%", new String[]{"TABLE"})) {
                    System.out.println("\nCreated tables:");
                    while (rs.next()) {
                        String tableName = rs.getString("TABLE_NAME");
                        if (tableName.equalsIgnoreCase("houses") || tableName.equalsIgnoreCase("tenants")) {
                            System.out.println("- " + tableName);
                        }
                    }
                }
                
            }
        } catch (Exception e) {
            System.err.println("Error creating database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}