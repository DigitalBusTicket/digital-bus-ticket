package busticket.util;

import busticket.model.Ticket;
import busticket.model.Trip;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

// Searches active trips for tickets matching passenger name, phone number, and travel date.
public class TicketFinder {

    // Holds a matched ticket together with its trip.
    public static class Result {
        private Ticket ticket;
        private Trip trip;

        public Result(Ticket ticket, Trip trip) {
            this.ticket = ticket;
            this.trip = trip;
        }

        public Ticket getTicket() {
            return ticket;
        }

        public Trip getTrip() {
            return trip;
        }
    }

    public static List<Result> find(Map<String, Trip> trips, String name, String phone, LocalDate date) {
        List<Result> matches = new ArrayList<>();
        if (trips == null || name == null || phone == null || date == null) {
            return matches;
        }

        String cleanName = Trip.cleanText(name);
        String cleanPhone = Trip.cleanText(phone);
        if (cleanName.isEmpty() || cleanPhone.isEmpty()) {
            return matches;
        }

        for (Trip trip : trips.values()) {
            String status = trip.getStatus();
            if ("FINISHED".equals(status) || "CANCELLED".equals(status)) {
                continue;
            }
            if (!date.equals(trip.getDate())) {
                continue;
            }

            for (Ticket ticket : trip.getTickets().values()) {
                boolean phoneMatches = cleanPhone.equals(Trip.cleanText(ticket.getPassengerPhone()));
                boolean nameMatches = cleanName.equalsIgnoreCase(Trip.cleanText(ticket.getPassengerName()));
                if (phoneMatches && nameMatches) {
                    matches.add(new Result(ticket, trip));
                }
            }
        }

        matches.sort(Comparator
                .comparing((Result r) -> r.getTrip().getDeparture())
                .thenComparingInt(r -> r.getTicket().getSeatNumber()));
        return matches;
    }
}
