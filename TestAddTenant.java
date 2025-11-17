import java.sql.Date;

public class TestAddTenant {
    public static void main(String[] args) {
        System.out.println("Starting TestAddTenant...");
        
        // First add a house
        HouseDAO houseDAO = new HouseDAO();
        House house = new House(
            "Test House",
            1000.0,
            2,
            1,
            800,
            "Test Owner",
            "555-0000"
        );
        
        try {
            boolean houseAdded = houseDAO.addHouse(house);
            System.out.println("House added: " + houseAdded);
            
            if (houseAdded) {
                // Now add a tenant
                TenantDAO tenantDAO = new TenantDAO();
                Tenant tenant = new Tenant(
                    "Test Tenant",
                    "test@email.com",
                    "555-1111",
                    house.getId(),
                    Date.valueOf("2025-01-01"),
                    Date.valueOf("2025-12-31")
                );
                
                boolean tenantAdded = tenantDAO.addTenant(tenant);
                System.out.println("Tenant added: " + tenantAdded);
                System.out.println("Generated tenant ID: " + tenant.getId());
                
                // Verify we can retrieve the tenant
                System.out.println("\nListing all tenants:");
                for (Tenant t : tenantDAO.getAllTenants()) {
                    System.out.println("Tenant ID: " + t.getId());
                    System.out.println("Name: " + t.getName());
                    System.out.println("Email: " + t.getEmail());
                    System.out.println("House ID: " + t.getHouseId());
                    System.out.println("--------------------");
                }
            }
        } catch (Exception e) {
            System.err.println("Error in test: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("TestAddTenant finished.");
    }
}