import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HouseDAO {
    
    public boolean addHouse(House house) throws SQLException {
        String sql = "INSERT INTO houses (address, rent_amount, bedrooms, bathrooms, area_sqft, owner_name, contact_number) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, house.getAddress());
            pstmt.setDouble(2, house.getRentAmount());
            pstmt.setInt(3, house.getBedrooms());
            pstmt.setInt(4, house.getBathrooms());
            pstmt.setInt(5, house.getAreaSqft());
            pstmt.setString(6, house.getOwnerName());
            pstmt.setString(7, house.getContactNumber());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        house.setId(generatedKeys.getInt(1));
                        System.out.println("Added house with ID: " + house.getId());
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    public List<House> getAllHouses() {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT * FROM houses";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                House house = new House();
                house.setId(rs.getInt("id"));
                house.setAddress(rs.getString("address"));
                house.setRentAmount(rs.getDouble("rent_amount"));
                house.setBedrooms(rs.getInt("bedrooms"));
                house.setBathrooms(rs.getInt("bathrooms"));
                house.setAreaSqft(rs.getInt("area_sqft"));
                house.setAvailable(rs.getBoolean("available"));
                house.setOwnerName(rs.getString("owner_name"));
                house.setContactNumber(rs.getString("contact_number"));
                
                houses.add(house);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return houses;
    }
    
    public boolean updateHouse(House house) {
        String sql = "UPDATE houses SET address=?, rent_amount=?, bedrooms=?, bathrooms=?, " +
                    "area_sqft=?, available=?, owner_name=?, contact_number=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, house.getAddress());
            pstmt.setDouble(2, house.getRentAmount());
            pstmt.setInt(3, house.getBedrooms());
            pstmt.setInt(4, house.getBathrooms());
            pstmt.setInt(5, house.getAreaSqft());
            pstmt.setBoolean(6, house.isAvailable());
            pstmt.setString(7, house.getOwnerName());
            pstmt.setString(8, house.getContactNumber());
            pstmt.setInt(9, house.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteHouse(int houseId) {
        String sql = "DELETE FROM houses WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, houseId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<House> getAvailableHouses() {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT * FROM houses WHERE available = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                House house = new House();
                house.setId(rs.getInt("id"));
                house.setAddress(rs.getString("address"));
                house.setRentAmount(rs.getDouble("rent_amount"));
                house.setBedrooms(rs.getInt("bedrooms"));
                house.setBathrooms(rs.getInt("bathrooms"));
                house.setAreaSqft(rs.getInt("area_sqft"));
                house.setAvailable(rs.getBoolean("available"));
                house.setOwnerName(rs.getString("owner_name"));
                house.setContactNumber(rs.getString("contact_number"));
                
                houses.add(house);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return houses;
    }
    
    // NEW SEARCH METHODS ADDED BELOW
    
    public List<House> searchHousesByRent(double minRent, double maxRent) {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT * FROM houses WHERE rent_amount BETWEEN ? AND ? AND available = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, minRent);
            pstmt.setDouble(2, maxRent);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                House house = new House();
                house.setId(rs.getInt("id"));
                house.setAddress(rs.getString("address"));
                house.setRentAmount(rs.getDouble("rent_amount"));
                house.setBedrooms(rs.getInt("bedrooms"));
                house.setBathrooms(rs.getInt("bathrooms"));
                house.setAreaSqft(rs.getInt("area_sqft"));
                house.setAvailable(rs.getBoolean("available"));
                house.setOwnerName(rs.getString("owner_name"));
                house.setContactNumber(rs.getString("contact_number"));
                
                houses.add(house);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return houses;
    }

    public List<House> searchHousesByBedrooms(int minBedrooms, int maxBedrooms) {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT * FROM houses WHERE bedrooms BETWEEN ? AND ? AND available = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, minBedrooms);
            pstmt.setInt(2, maxBedrooms);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                House house = new House();
                house.setId(rs.getInt("id"));
                house.setAddress(rs.getString("address"));
                house.setRentAmount(rs.getDouble("rent_amount"));
                house.setBedrooms(rs.getInt("bedrooms"));
                house.setBathrooms(rs.getInt("bathrooms"));
                house.setAreaSqft(rs.getInt("area_sqft"));
                house.setAvailable(rs.getBoolean("available"));
                house.setOwnerName(rs.getString("owner_name"));
                house.setContactNumber(rs.getString("contact_number"));
                
                houses.add(house);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return houses;
    }

    public List<House> searchHousesAdvanced(double minRent, double maxRent, int minBedrooms, int maxBedrooms) {
        List<House> houses = new ArrayList<>();
        String sql = "SELECT * FROM houses WHERE rent_amount BETWEEN ? AND ? AND bedrooms BETWEEN ? AND ? AND available = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, minRent);
            pstmt.setDouble(2, maxRent);
            pstmt.setInt(3, minBedrooms);
            pstmt.setInt(4, maxBedrooms);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                House house = new House();
                house.setId(rs.getInt("id"));
                house.setAddress(rs.getString("address"));
                house.setRentAmount(rs.getDouble("rent_amount"));
                house.setBedrooms(rs.getInt("bedrooms"));
                house.setBathrooms(rs.getInt("bathrooms"));
                house.setAreaSqft(rs.getInt("area_sqft"));
                house.setAvailable(rs.getBoolean("available"));
                house.setOwnerName(rs.getString("owner_name"));
                house.setContactNumber(rs.getString("contact_number"));
                
                houses.add(house);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return houses;
    }
}