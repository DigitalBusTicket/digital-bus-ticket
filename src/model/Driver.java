package model;

// Represents a bus driver assigned to a specific bus code.
public class Driver extends User {
    private String assignedBusCode;

    public Driver(String id, String name, String username, String password, String assignedBusCode) {
        super(id, name, username, password);
        this.assignedBusCode = (assignedBusCode == null) ? "" : assignedBusCode.trim().toUpperCase();
    }

    public String getAssignedBusCode() {
        return assignedBusCode;
    }

    @Override
    public String getRole() {
        return "DRIVER";
    }
}
