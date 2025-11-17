public class TestAddHouse {
    public static void main(String[] args) {
        System.out.println("Starting TestAddHouse...");

        HouseDAO houseDAO = new HouseDAO();

        House house = new House(
            "123 Example St",
            1200.0,
            2,
            1,
            900,
            "Owner Name",
            "555-1234"
        );

        try {
            boolean ok = houseDAO.addHouse(house);
            System.out.println("addHouse returned: " + ok);
        } catch (Exception e) {
            System.err.println("Exception while adding house:");
            e.printStackTrace();
        }

        System.out.println("TestAddHouse finished.");
    }
}
