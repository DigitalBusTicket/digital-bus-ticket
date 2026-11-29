package model;

// Represents an administrator who manages buses and exports reports.
public class Administrator extends User {
    public Administrator(String id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
