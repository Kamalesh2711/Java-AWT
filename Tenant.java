import java.sql.Date;

public class Tenant {
    private int id;
    private String name;
    private String email;
    private String phone;
    private int houseId;
    private Date leaseStart;
    private Date leaseEnd;
    
    public Tenant() {}
    
    public Tenant(String name, String email, String phone, int houseId, 
                  Date leaseStart, Date leaseEnd) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.houseId = houseId;
        this.leaseStart = leaseStart;
        this.leaseEnd = leaseEnd;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public int getHouseId() { return houseId; }
    public void setHouseId(int houseId) { this.houseId = houseId; }
    
    public Date getLeaseStart() { return leaseStart; }
    public void setLeaseStart(Date leaseStart) { this.leaseStart = leaseStart; }
    
    public Date getLeaseEnd() { return leaseEnd; }
    public void setLeaseEnd(Date leaseEnd) { this.leaseEnd = leaseEnd; }
}