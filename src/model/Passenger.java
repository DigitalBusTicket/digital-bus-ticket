package model;

// Represents a passenger who searches buses and buys tickets.
public class Passenger extends User {
    public Passenger(String id, String name, String username, String password) {
        super(id, name, username, password);
    }

    @Override
    public String getRole() {
        return "PASSENGER";
    }
}
