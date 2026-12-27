package busticket.util;

import busticket.model.Ticket;
import busticket.model.Trip;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// Summarizes booked seats, boarded counts, and revenue per trip and exports CSV reports.
public class ReportGenerator {
    private HashMap<String, Trip> trips;

    public ReportGenerator(HashMap<String, Trip> trips) {
        this.trips = (trips == null) ? new HashMap<>() : trips;
    }

    public HashMap<String, Trip> getTrips() {
        return trips;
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
            double total = 0.0;
            for (Ticket ticket : trip.getTickets().values()) {
                total += ticket.getAmount();
            }
            result.put(trip.getId(), total);
        }
        return result;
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

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            writer.write("tripId,busCode,route,date,departure,bookedSeats,boardedCount,revenue");
            writer.newLine();
            for (Trip trip : trips.values()) {
                String id = trip.getId();
                int booked = bookedMap.getOrDefault(id, 0);
                int boarded = boardedMap.getOrDefault(id, 0);
                double revenue = revenueMap.getOrDefault(id, 0.0);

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
        }
    }
}
