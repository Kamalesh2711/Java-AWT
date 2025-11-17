public class House {
    private int id;
    private String address;
    private double rentAmount;
    private int bedrooms;
    private int bathrooms;
    private int areaSqft;
    private boolean available;
    private String ownerName;
    private String contactNumber;
    
    public House() {}
    
    public House(String address, double rentAmount, int bedrooms, int bathrooms, 
                 int areaSqft, String ownerName, String contactNumber) {
        this.address = address;
        this.rentAmount = rentAmount;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.areaSqft = areaSqft;
        this.ownerName = ownerName;
        this.contactNumber = contactNumber;
        this.available = true;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public double getRentAmount() { return rentAmount; }
    public void setRentAmount(double rentAmount) { this.rentAmount = rentAmount; }
    
    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }
    
    public int getBathrooms() { return bathrooms; }
    public void setBathrooms(int bathrooms) { this.bathrooms = bathrooms; }
    
    public int getAreaSqft() { return areaSqft; }
    public void setAreaSqft(int areaSqft) { this.areaSqft = areaSqft; }
    
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}