import java.sql.Date;

public class TestSystem {
    public static void main(String[] args) {
        try {
            System.out.println("Testing House Renting System...");
            
            // 1. Test Database Connection
            System.out.println("\n1. Testing database connection...");
            try {
                DatabaseConnection.getConnection();
                System.out.println("✓ Database connection successful");
            } catch (Exception e) {
                System.err.println("✗ Database connection failed: " + e.getMessage());
                return;
            }
            
            // 2. Test Adding House
            System.out.println("\n2. Testing house addition...");
            HouseDAO houseDAO = new HouseDAO();
            House house = new House(
                "123 Test St",
                1500.0,
                3,
                2,
                1200,
                "Test Owner",
                "555-0123"
            );
            
            try {
                boolean houseAdded = houseDAO.addHouse(house);
                if (houseAdded) {
                    System.out.println("✓ House added successfully with ID: " + house.getId());
                } else {
                    System.out.println("✗ Failed to add house");
                }
            } catch (Exception e) {
                System.err.println("✗ Error adding house: " + e.getMessage());
                return;
            }
            
            // 3. Test Adding Tenant
            System.out.println("\n3. Testing tenant addition...");
            TenantDAO tenantDAO = new TenantDAO();
            Tenant tenant = new Tenant(
                "John Doe",
                "john@example.com",
                "555-4567",
                house.getId(),
                Date.valueOf("2025-11-01"),
                Date.valueOf("2026-10-31")
            );
            
            try {
                boolean tenantAdded = tenantDAO.addTenant(tenant);
                if (tenantAdded) {
                    System.out.println("✓ Tenant added successfully with ID: " + tenant.getId());
                } else {
                    System.err.println("✗ Failed to add tenant");
                }
            } catch (Exception e) {
                System.err.println("✗ Error adding tenant: " + e.getMessage());
                return;
            }
            
            // 4. Test Retrieving Data
            System.out.println("\n4. Testing data retrieval...");
            System.out.println("\nHouses in database:");
            for (House h : houseDAO.getAllHouses()) {
                System.out.println("- " + h.getId() + ": " + h.getAddress() + " ($" + h.getRentAmount() + ")");
            }
            
            System.out.println("\nTenants in database:");
            for (Tenant t : tenantDAO.getAllTenants()) {
                System.out.println("- " + t.getId() + ": " + t.getName() + " (House ID: " + t.getHouseId() + ")");
            }
            
            System.out.println("\nAll tests completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Unexpected error during testing:");
            e.printStackTrace();
        }
    }
}