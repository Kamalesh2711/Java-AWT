import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TenantDAO {
    
    public boolean addTenant(Tenant tenant) {
        String sql = "INSERT INTO tenants (name, email, phone, house_id, lease_start, lease_end) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, tenant.getName());
            pstmt.setString(2, tenant.getEmail());
            pstmt.setString(3, tenant.getPhone());
            pstmt.setInt(4, tenant.getHouseId());
            pstmt.setDate(5, tenant.getLeaseStart());
            pstmt.setDate(6, tenant.getLeaseEnd());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated tenant ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tenant.setId(generatedKeys.getInt(1));
                        // Only update house availability if tenant was added successfully
                        updateHouseAvailability(tenant.getHouseId(), false);
                        System.out.println("Added tenant with ID: " + tenant.getId());
                        return true;
                    }
                }
            }
            return false;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void updateHouseAvailability(int houseId, boolean available) {
        String sql = "UPDATE houses SET available = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, available);
            pstmt.setInt(2, houseId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<Tenant> getAllTenants() {
        List<Tenant> tenants = new ArrayList<>();
        String sql = "SELECT * FROM tenants";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Tenant tenant = new Tenant();
                tenant.setId(rs.getInt("id"));
                tenant.setName(rs.getString("name"));
                tenant.setEmail(rs.getString("email"));
                tenant.setPhone(rs.getString("phone"));
                tenant.setHouseId(rs.getInt("house_id"));
                tenant.setLeaseStart(rs.getDate("lease_start"));
                tenant.setLeaseEnd(rs.getDate("lease_end"));
                
                tenants.add(tenant);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return tenants;
    }
    
    public boolean deleteTenant(int tenantId) {
        String sql = "DELETE FROM tenants WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, tenantId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}