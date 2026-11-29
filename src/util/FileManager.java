package util;

import model.Administrator;
import model.Bus;
import model.Driver;
import model.Passenger;
import model.Route;
import model.Ticket;
import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

// Handles reading and writing buses, tickets, and users using CSV files.
public class FileManager {
    private static final String BUSES_FILE = "data/buses.csv";
    private static final String TICKETS_FILE = "data/tickets.csv";
    private static final String USERS_FILE = "data/users.csv";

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
                if (parts.length < 6) {
                    continue;
                }
                try {
                    String code = parts[0].trim().toUpperCase();
                    String plate = parts[1].trim();
                    String origin = parts[2].trim();
                    String destination = parts[3].trim();
                    double fare = Double.parseDouble(parts[4].trim());
                    int capacity = Integer.parseInt(parts[5].trim());

                    Bus bus = new Bus(code, plate, new Route(origin, destination), fare, capacity);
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

    public static void loadTickets(HashMap<String, Bus> buses) {
        if (buses == null) {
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
                if (parts.length < 7) {
                    continue;
                }
                try {
                    String ref = parts[0].trim();
                    String busCode = parts[1].trim().toUpperCase();
                    int seatNo = Integer.parseInt(parts[2].trim());
                    String passengerId = parts[3].trim();
                    double amount = Double.parseDouble(parts[4].trim());
                    String status = parts[5].trim().toUpperCase();
                    String dateTime = parts[6].trim();

                    Bus bus = buses.get(busCode);
                    if (bus != null) {
                        Ticket ticket = new Ticket(ref, busCode, seatNo, passengerId, amount, status, dateTime);
                        bus.restoreTicket(ticket);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Skipping invalid ticket row: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tickets: " + e.getMessage());
        }
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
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
                if (parts.length < 6) {
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                String username = parts[2].trim();
                String password = parts[3].trim();
                String role = parts[4].trim().toUpperCase();
                String busCode = parts[5].trim().toUpperCase();

                if ("PASSENGER".equals(role)) {
                    users.add(new Passenger(id, name, username, password));
                } else if ("DRIVER".equals(role)) {
                    users.add(new Driver(id, name, username, password, busCode));
                } else if ("ADMIN".equals(role)) {
                    users.add(new Administrator(id, name, username, password));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    public static void saveBuses(HashMap<String, Bus> buses) {
        if (buses == null) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BUSES_FILE))) {
            writer.write("code,plate,origin,destination,fare,capacity");
            writer.newLine();
            for (Bus bus : buses.values()) {
                writer.write(bus.getCode() + ","
                        + bus.getPlate() + ","
                        + bus.getRoute().getOrigin() + ","
                        + bus.getRoute().getDestination() + ","
                        + bus.getFare() + ","
                        + bus.getCapacity());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving buses: " + e.getMessage());
        }
    }

    public static void saveTickets(HashMap<String, Bus> buses) {
        if (buses == null) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TICKETS_FILE))) {
            writer.write("ref,busCode,seatNo,passengerId,amount,status,dateTime");
            writer.newLine();
            for (Bus bus : buses.values()) {
                for (Ticket ticket : bus.getAllTickets()) {
                    writer.write(ticket.getReference() + ","
                            + ticket.getBusCode() + ","
                            + ticket.getSeatNumber() + ","
                            + ticket.getPassengerId() + ","
                            + ticket.getAmount() + ","
                            + ticket.getStatus() + ","
                            + ticket.getDateTime());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving tickets: " + e.getMessage());
        }
    }
}
