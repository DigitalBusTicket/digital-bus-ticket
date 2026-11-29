package util;

import model.Bus;
import model.Ticket;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Generates ticket, revenue, and seat usage summaries and exports CSV reports.
public class ReportGenerator {
    private HashMap<String, Bus> buses;

    public ReportGenerator(HashMap<String, Bus> buses) {
        this.buses = (buses == null) ? new HashMap<>() : buses;
    }

    public HashMap<String, Bus> getBuses() {
        return buses;
    }

    public Map<String, Integer> ticketsPerBus() {
        Map<String, Integer> result = new HashMap<>();
        for (Bus bus : buses.values()) {
            result.put(bus.getCode(), bus.getAllTickets().size());
        }
        return result;
    }

    public Map<String, Double> revenuePerBus() {
        Map<String, Double> result = new HashMap<>();
        for (Bus bus : buses.values()) {
            double total = 0.0;
            for (Ticket ticket : bus.getAllTickets()) {
                total += ticket.getAmount();
            }
            result.put(bus.getCode(), total);
        }
        return result;
    }

    public Map<String, Integer> seatUsage() {
        Map<String, Integer> result = new HashMap<>();
        for (Bus bus : buses.values()) {
            int inUse = bus.getCapacity() - bus.getFreeSeats();
            result.put(bus.getCode(), inUse);
        }
        return result;
    }

    public void exportToCSV(String fileName) throws IOException {
        File reportsDir = new File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        File outputFile = new File(reportsDir, fileName);
        Map<String, Integer> ticketsMap = ticketsPerBus();
        Map<String, Double> revenueMap = revenuePerBus();
        Map<String, Integer> usageMap = seatUsage();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write("busCode,route,ticketsSold,revenue,seatsInUse,capacity");
            writer.newLine();
            for (Bus bus : buses.values()) {
                String code = bus.getCode();
                int sold = ticketsMap.getOrDefault(code, 0);
                double revenue = revenueMap.getOrDefault(code, 0.0);
                int inUse = usageMap.getOrDefault(code, 0);

                // Use Locale.US so decimal numbers always use a dot instead of a comma.
                writer.write(String.format(Locale.US, "%s,%s,%d,%.2f,%d,%d",
                        code,
                        bus.getRoute().toString(),
                        sold,
                        revenue,
                        inUse,
                        bus.getCapacity()));
                writer.newLine();
            }
        }
    }
}
