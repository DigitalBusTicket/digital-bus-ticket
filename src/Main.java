import model.Bus;
import model.User;
import util.FileManager;

import java.util.ArrayList;
import java.util.HashMap;

// Entry point for the Digital Bus Ticket Management System.
public class Main {
    public static void main(String[] args) {
        HashMap<String, Bus> buses = FileManager.loadBuses();
        FileManager.loadTickets(buses);
        ArrayList<User> users = FileManager.loadUsers();

        int ticketCount = 0;
        for (Bus bus : buses.values()) {
            ticketCount += bus.getAllTickets().size();
        }

        System.out.println("Digital Bus Ticket System started");
        System.out.println("Loaded " + buses.size() + " bus(es), "
                + ticketCount + " ticket(s), and "
                + users.size() + " user(s).");
    }
}
