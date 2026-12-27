package busticket.util;

import busticket.model.Ticket;
import busticket.model.Trip;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Summarizes booked seats, boarded counts, and revenue per trip and exports CSV reports.
public class ReportGenerator {
    private HashMap<String, Trip> trips;

    // Represents one row in the sales summary table, including the TOTAL summary row.
    public static class SalesRow {
        private String label;
        private int booked;
        private int boarded;
        private double revenue;
        private boolean total;

        public SalesRow(String label, int booked, int boarded, double revenue, boolean total) {
            this.label = label;
            this.booked = booked;
            this.boarded = boarded;
            this.revenue = revenue;
            this.total = total;
        }

        public String getLabel() {
            return label;
        }

        public int getBooked() {
            return booked;
        }

        public int getBoarded() {
            return boarded;
        }

        public double getRevenue() {
            return revenue;
        }

        public boolean isTotal() {
            return total;
        }
    }

    public ReportGenerator(HashMap<String, Trip> trips) {
        this.trips = (trips == null) ? new HashMap<>() : trips;
    }

    public HashMap<String, Trip> getTrips() {
        return trips;
    }

    public static String formatTripLabel(Trip trip) {
        if (trip == null) {
            return "";
        }
        return TimeFormat.date(trip.getDate()) + ", "
                + TimeFormat.time(trip.getDeparture()) + ", "
                + trip.getOrigin() + " to " + trip.getDestination();
    }

    public List<SalesRow> buildSalesRows() {
        List<Trip> sorted = new ArrayList<>(trips.values());
        sorted.sort(Comparator.comparing(Trip::getDate).thenComparing(Trip::getDeparture));

        List<SalesRow> rows = new ArrayList<>();
        int totalBooked = 0;
        int totalBoarded = 0;
        double totalRevenue = 0.0;

        for (Trip trip : sorted) {
            int booked = trip.getTickets().size();
            int boarded = trip.getBoardedCount();
            double rev = tripRevenue(trip);

            totalBooked += booked;
            totalBoarded += boarded;
            totalRevenue += rev;

            rows.add(new SalesRow(formatTripLabel(trip), booked, boarded, rev, false));
        }
        rows.add(new SalesRow("TOTAL", totalBooked, totalBoarded, totalRevenue, true));
        return rows;
    }

    public Map<String, Integer> bookedSeatsPerTrip() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Trip trip : trips.values()) {
            result.put(trip.getId(), trip.getTickets().size());
        }
        return result;
    }

    public Map<String, Integer> boardedCountPerTrip() {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Trip trip : trips.values()) {
            result.put(trip.getId(), trip.getBoardedCount());
        }
        return result;
    }

    public Map<String, Double> revenuePerTrip() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Trip trip : trips.values()) {
            result.put(trip.getId(), tripRevenue(trip));
        }
        return result;
    }

    private double tripRevenue(Trip trip) {
        double total = 0.0;
        for (Ticket ticket : trip.getTickets().values()) {
            total += ticket.getAmount();
        }
        return total;
    }

    public void exportToCSV(String fileName) throws IOException {
        File reportsDir = new File("reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        File outputFile = new File(reportsDir, fileName);
        Map<String, Integer> bookedMap = bookedSeatsPerTrip();
        Map<String, Integer> boardedMap = boardedCountPerTrip();
        Map<String, Double> revenueMap = revenuePerTrip();

        int totalBooked = 0;
        int totalBoarded = 0;
        double totalRevenue = 0.0;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write("tripId,busCode,route,date,departure,bookedSeats,boardedCount,revenue");
            writer.newLine();
            for (Trip trip : trips.values()) {
                String id = trip.getId();
                int booked = bookedMap.getOrDefault(id, 0);
                int boarded = boardedMap.getOrDefault(id, 0);
                double revenue = revenueMap.getOrDefault(id, 0.0);

                totalBooked += booked;
                totalBoarded += boarded;
                totalRevenue += revenue;

                // Use Locale.US so decimals always use '.' instead of ','.
                writer.write(String.format(Locale.US, "%s,%s,%s - %s,%s,%s,%d,%d,%.2f",
                        id,
                        trip.getBusCode(),
                        trip.getOrigin(),
                        trip.getDestination(),
                        trip.getDate(),
                        trip.getDeparture(),
                        booked,
                        boarded,
                        revenue));
                writer.newLine();
            }
            writer.write(String.format(Locale.US, "TOTAL,,,,,%d,%d,%.2f",
                    totalBooked, totalBoarded, totalRevenue));
            writer.newLine();
        }
    }
}
