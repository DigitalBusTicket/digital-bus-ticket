package busticket.util;

import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Trip;
import busticket.model.User;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

// Seeds fictional initial staff, buses, and trips when users.csv is missing or empty.
public class SampleData {
    private static final String CREDENTIALS_FILE = "data/first_run_credentials.txt";

    // Holds generated seed collections and starter credentials before saving
    // hashes.
    public static class SeedBundle {
        private HashMap<String, User> users;
        private HashMap<String, Bus> buses;
        private HashMap<String, Trip> trips;
        private Map<String, String> plainPasswords;

        public SeedBundle(HashMap<String, User> users, HashMap<String, Bus> buses,
                HashMap<String, Trip> trips, Map<String, String> plainPasswords) {
            this.users = users;
            this.buses = buses;
            this.trips = trips;
            this.plainPasswords = plainPasswords;
        }

        public HashMap<String, User> getUsers() {
            return users;
        }

        public HashMap<String, Bus> getBuses() {
            return buses;
        }

        public HashMap<String, Trip> getTrips() {
            return trips;
        }

        public Map<String, String> getPlainPasswords() {
            return plainPasswords;
        }
    }

    public static void seedIfEmpty() {
        HashMap<String, User> existingUsers = FileManager.loadUsers();
        if (!existingUsers.isEmpty()) {
            return;
        }

        SeedBundle bundle = createSeedBundle();

        FileManager.saveUsers(bundle.getUsers());
        FileManager.saveBuses(bundle.getBuses());
        FileManager.saveTrips(bundle.getTrips());
        FileManager.saveTickets(bundle.getTrips());

        printAndSaveCredentials(bundle.getPlainPasswords());
    }

    public static SeedBundle createSeedBundle() {
        HashMap<String, User> users = new HashMap<>();
        HashMap<String, Bus> buses = new HashMap<>();
        HashMap<String, Trip> trips = new HashMap<>();
        Map<String, String> plainPasswords = new LinkedHashMap<>();

        String adminPass = "admin123";
        plainPasswords.put("admin", adminPass);
        Administrator admin = new Administrator(
                "admin",
                PasswordUtil.hash(adminPass),
                "System Administrator",
                "0900000000");
        users.put(admin.getUsername(), admin);

        String[][] driverDefs = {
                { "driver1", "driver1", "Kebede Alemu", "0900000001", "0900000011", "B101", "AA-10101", "45" },
                { "driver2", "driver2", "Tesfaye Bekele", "0900000002", "0900000012", "B102", "AA-10102", "50" },
                { "driver3", "driver3", "Abdi Mohammed", "0900000003", "0900000013", "B103", "AA-10103", "40" },
                { "driver4", "driver4", "Dawit Haile", "0900000004", "0900000014", "B104", "AA-10104", "45" },
                { "driver5", "driver5", "Mulugeta Tadesse", "0900000005", "0900000015", "B105", "AA-10105", "30" }
        };

        for (String[] def : driverDefs) {
            String username = def[0];
            String pass = def[1];
            String name = def[2];
            String phone = def[3];
            String telebirr = def[4];
            String busCode = def[5];
            String plate = def[6];
            int capacity = Integer.parseInt(def[7]);

            plainPasswords.put(username, pass);
            Driver driver = new Driver(username, PasswordUtil.hash(pass), name, phone, telebirr, busCode);
            Bus bus = new Bus(busCode, plate, capacity, username);
            users.put(username, driver);
            buses.put(busCode, bus);
        }

        LocalDate today = TimeFormat.nowEat().toLocalDate();
        addSeedTrip(trips, buses, "B101", "Addis Ababa", "Adama",
                today.plusDays(1), LocalTime.of(7, 0), LocalTime.of(9, 0), false, 150.0);
        addSeedTrip(trips, buses, "B102", "Addis Ababa", "Hawassa",
                today.plusDays(1), LocalTime.of(6, 30), LocalTime.of(11, 30), false, 400.0);
        addSeedTrip(trips, buses, "B103", "Addis Ababa", "Bahir Dar",
                today.plusDays(2), LocalTime.of(20, 0), LocalTime.of(6, 0), true, 750.0);
        addSeedTrip(trips, buses, "B104", "Addis Ababa", "Dire Dawa",
                today.plusDays(2), LocalTime.of(21, 0), LocalTime.of(6, 30), true, 800.0);
        addSeedTrip(trips, buses, "B105", "Addis Ababa", "Jimma",
                today.plusDays(3), LocalTime.of(7, 0), LocalTime.of(14, 0), false, 550.0);
        addSeedTrip(trips, buses, "B102", "Addis Ababa", "Gojam",
                today.plusDays(4), LocalTime.of(8, 0), LocalTime.of(15, 0), false, 600.0);

        return new SeedBundle(users, buses, trips, plainPasswords);
    }

    private static void addSeedTrip(HashMap<String, Trip> trips, HashMap<String, Bus> buses,
            String busCode, String origin, String destination,
            LocalDate date, LocalTime departure, LocalTime arrival,
            boolean arrivesNextDay, double fare) {
        int capacity = buses.get(busCode).getCapacity();
        Trip trip = new Trip(busCode, origin, destination, date, departure, arrival,
                arrivesNextDay, fare, capacity);
        trips.put(trip.getId(), trip);
    }

    private static void printAndSaveCredentials(Map<String, String> plainPasswords) {
        System.out.println("=== Starter staff credentials ===");
        for (Map.Entry<String, String> entry : plainPasswords.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
        System.out.println("=================================");

        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CREDENTIALS_FILE))) {
            writer.write("Starter staff credentials (change passwords before production use):");
            writer.newLine();
            for (Map.Entry<String, String> entry : plainPasswords.entrySet()) {
                writer.write(entry.getKey() + " : " + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing first-run credentials: " + e.getMessage());
        }
    }
}
