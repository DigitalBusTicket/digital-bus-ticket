package busticket.util;

import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Trip;
import busticket.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;

// Seeds obviously fake sample data when users.csv is missing or empty.
public class SampleData {
    public static void seedIfEmpty() {
        HashMap<String, User> existingUsers = FileManager.loadUsers();
        if (!existingUsers.isEmpty()) {
            return;
        }

        HashMap<String, User> users = new HashMap<>();
        Administrator admin = new Administrator(
                "admin",
                PasswordUtil.hash("admin123"),
                "Fake Admin",
                "0900000001");
        Driver driver = new Driver(
                "driver1",
                PasswordUtil.hash("driver123"),
                "Fake Driver",
                "0900000002",
                "0900000002",
                "B101");
        users.put(admin.getUsername(), admin);
        users.put(driver.getUsername(), driver);

        HashMap<String, Bus> buses = new HashMap<>();
        Bus bus = new Bus("B101", "AA-00001", 30, "driver1");
        buses.put(bus.getCode(), bus);

        HashMap<String, Trip> trips = new HashMap<>();
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                250.0,
                bus.getCapacity());
        trips.put(trip.getId(), trip);

        FileManager.saveUsers(users);
        FileManager.saveBuses(buses);
        FileManager.saveTrips(trips);
        FileManager.saveTickets(trips);
    }
}
