package busticket.model;

// Administrator account for managing buses, drivers, trips, and reports.
public class Administrator extends User {
    public Administrator(String username, String passwordHash, String name, String phone) {
        super(username, passwordHash, name, phone);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
