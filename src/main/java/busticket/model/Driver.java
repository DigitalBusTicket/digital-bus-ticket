package busticket.model;

// Driver account linked to a single bus and a Telebirr receiving number.
public class Driver extends User {
    private String telebirrNumber;
    private String busCode;

    public Driver(String username, String passwordHash, String name, String phone,
                  String telebirrNumber, String busCode) {
        super(username, passwordHash, name, phone);
        this.telebirrNumber = telebirrNumber;
        this.busCode = (busCode == null) ? "" : busCode.trim().toUpperCase();
    }

    public String getTelebirrNumber() {
        return telebirrNumber;
    }

    public String getBusCode() {
        return busCode;
    }

    @Override
    public String getRole() {
        return "DRIVER";
    }
}
