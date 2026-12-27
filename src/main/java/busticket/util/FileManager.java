package busticket.util;

import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;

// Loads and saves buses, users, trips, and tickets using CSV files in data/.
public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String BUSES_FILE = "data/buses.csv";
    private static final String USERS_FILE = "data/users.csv";
    private static final String TRIPS_FILE = "data/trips.csv";
    private static final String TICKETS_FILE = "data/tickets.csv";

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static HashMap<String, Bus> loadBuses() {
        HashMap<String, Bus> buses = new HashMap<>();
        File file = new File(BUSES_FILE);
        if (!file.exists()) {
            return buses;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header line.
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 4) {
                    continue;
                }
                try {
                    String code = parts[0].trim().toUpperCase();
                    String plate = parts[1].trim();
                    int capacity = Integer.parseInt(parts[2].trim());
                    String driverUsername = parts[3].trim();
                    Bus bus = new Bus(code, plate, capacity, driverUsername);
                    buses.put(bus.getCode(), bus);
                } catch (NumberFormatException e) {
                    System.err.println("Skipping invalid bus row: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading buses: " + e.getMessage());
        }
        return buses;
    }

    public static HashMap<String, User> loadUsers() {
        HashMap<String, User> users = new HashMap<>();
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return users;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header line.
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 7) {
                    continue;
                }
                String username = parts[0].trim();
                String passwordHash = parts[1].trim();
                String role = parts[2].trim().toUpperCase();
                String name = parts[3].trim();
                String phone = parts[4].trim();
                String telebirrNumber = parts[5].trim();
                String busCode = parts[6].trim().toUpperCase();

                if ("ADMIN".equals(role)) {
                    users.put(username, new Administrator(username, passwordHash, name, phone));
                } else if ("DRIVER".equals(role)) {
                    users.put(username, new Driver(username, passwordHash, name, phone, telebirrNumber, busCode));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    public static HashMap<String, Trip> loadTrips(HashMap<String, Bus> buses) {
        HashMap<String, Trip> trips = new HashMap<>();
        File file = new File(TRIPS_FILE);
        if (!file.exists()) {
            return trips;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header line.
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                Trip trip = parseTripLine(line, buses);
                if (trip != null) {
                    trips.put(trip.getId(), trip);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading trips: " + e.getMessage());
        }
        return trips;
    }

    public static Trip parseTripLine(String line, HashMap<String, Bus> buses) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split(",", -1);
        if (parts.length < 9) {
            return null;
        }
        try {
            String id = parts[0].trim();
            String busCode = parts[1].trim().toUpperCase();
            Bus bus = (buses == null) ? null : buses.get(busCode);
            if (bus == null) {
                return null;
            }
            String origin = parts[2].trim();
            String destination = parts[3].trim();
            LocalDate date = LocalDate.parse(parts[4].trim(), DATE_FMT);
            LocalTime departure = LocalTime.parse(parts[5].trim(), TIME_FMT);
            LocalTime arrival = LocalTime.parse(parts[6].trim(), TIME_FMT);
            double fare = Double.parseDouble(parts[7].trim());
            String status = parts[8].trim().toUpperCase();
            // Old 9-column rows without arrivesNextDay load as false.
            boolean arrivesNextDay = parts.length >= 10 && Boolean.parseBoolean(parts[9].trim());

            return new Trip(id, busCode, origin, destination, date,
                    departure, arrival, arrivesNextDay, fare, status, bus.getCapacity());
        } catch (DateTimeParseException | NumberFormatException e) {
            System.err.println("Skipping invalid trip row: " + line);
            return null;
        }
    }

    public static void loadTickets(HashMap<String, Trip> trips) {
        if (trips == null) {
            return;
        }
        File file = new File(TICKETS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            reader.readLine(); // Skip header line.
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 9) {
                    continue;
                }
                try {
                    String reference = parts[0].trim();
                    String tripId = parts[1].trim();
                    Trip trip = trips.get(tripId);
                    if (trip == null) {
                        continue;
                    }
                    int seat = Integer.parseInt(parts[2].trim());
                    String name = parts[3].trim();
                    String phone = parts[4].trim();
                    double amount = Double.parseDouble(parts[5].trim());
                    String txnId = parts[6].trim();
                    String status = parts[7].trim().toUpperCase();
                    LocalDateTime bookedAt = LocalDateTime.parse(parts[8].trim(), DATE_TIME_FMT);

                    Ticket ticket = new Ticket(reference, tripId, seat, name, phone,
                            amount, txnId, status, bookedAt);
                    trip.restoreTicket(ticket);
                } catch (DateTimeParseException | NumberFormatException e) {
                    System.err.println("Skipping invalid ticket row: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tickets: " + e.getMessage());
        }
    }

    public static void saveBuses(HashMap<String, Bus> buses) {
        if (buses == null) {
            return;
        }
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BUSES_FILE))) {
            writer.write("code,plate,capacity,driverUsername");
            writer.newLine();
            for (Bus bus : buses.values()) {
                writer.write(bus.getCode() + ","
                        + bus.getPlate() + ","
                        + bus.getCapacity() + ","
                        + bus.getDriverUsername());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving buses: " + e.getMessage());
        }
    }

    public static void saveUsers(HashMap<String, User> users) {
        if (users == null) {
            return;
        }
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            writer.write("username,passwordHash,role,name,phone,telebirrNumber,busCode");
            writer.newLine();
            for (User user : users.values()) {
                String telebirr = "";
                String busCode = "";
                if (user instanceof Driver) {
                    Driver driver = (Driver) user;
                    telebirr = driver.getTelebirrNumber();
                    busCode = driver.getBusCode();
                }
                writer.write(user.getUsername() + ","
                        + user.getPasswordHash() + ","
                        + user.getRole() + ","
                        + user.getName() + ","
                        + user.getPhone() + ","
                        + telebirr + ","
                        + busCode);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static void saveTrips(HashMap<String, Trip> trips) {
        if (trips == null) {
            return;
        }
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRIPS_FILE))) {
            writer.write("id,busCode,origin,destination,date,departure,arrival,fare,status,arrivesNextDay");
            writer.newLine();
            for (Trip trip : trips.values()) {
                writer.write(trip.getId() + ","
                        + trip.getBusCode() + ","
                        + trip.getOrigin() + ","
                        + trip.getDestination() + ","
                        + trip.getDate().format(DATE_FMT) + ","
                        + trip.getDeparture().format(TIME_FMT) + ","
                        + trip.getExpectedArrival().format(TIME_FMT) + ","
                        + trip.getFare() + ","
                        + trip.getStatus() + ","
                        + trip.isArrivesNextDay());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving trips: " + e.getMessage());
        }
    }

    public static void saveTickets(HashMap<String, Trip> trips) {
        if (trips == null) {
            return;
        }
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TICKETS_FILE))) {
            writer.write("reference,tripId,seat,name,phone,amount,txnId,status,bookedAt");
            writer.newLine();
            for (Trip trip : trips.values()) {
                for (Ticket ticket : trip.getTickets().values()) {
                    writer.write(ticket.getReference() + ","
                            + ticket.getTripId() + ","
                            + ticket.getSeatNumber() + ","
                            + ticket.getPassengerName() + ","
                            + ticket.getPassengerPhone() + ","
                            + ticket.getAmount() + ","
                            + ticket.getPaymentTxnId() + ","
                            + ticket.getStatus() + ","
                            + ticket.getBookedAt().format(DATE_TIME_FMT));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving tickets: " + e.getMessage());
        }
    }

    private static void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
