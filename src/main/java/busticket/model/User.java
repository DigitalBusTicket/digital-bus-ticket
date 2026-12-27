package busticket.model;

// Abstract base class for staff accounts (ADMIN and DRIVER).
public abstract class User {
    private String username;
    private String passwordHash;
    private String name;
    private String phone;

    public User(String username, String passwordHash, String name, String phone) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public abstract String getRole();
}
