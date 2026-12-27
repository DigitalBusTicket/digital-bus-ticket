package busticket.model;

// Represents an intercity bus vehicle assigned to one driver.
public class Bus {
    private String code;
    private String plate;
    private int capacity;
    private String driverUsername;

    public Bus(String code, String plate, int capacity, String driverUsername) {
        this.code = (code == null) ? "" : code.trim().toUpperCase();
        this.plate = plate;
        this.capacity = capacity;
        this.driverUsername = driverUsername;
    }

    public String getCode() {
        return code;
    }

    public String getPlate() {
        return plate;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getDriverUsername() {
        return driverUsername;
    }
}
