package busticket;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.model.Trip;
import busticket.payment.TelebirrPayment;
import busticket.util.TicketFinder;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for TicketFinder lookup by passenger name, phone number, and travel date.
public class TicketFinderTest {

    private LocalDate tomorrow() {
        return LocalDate.now().plusDays(1);
    }

    private HashMap<String, Trip> createSampleTrips() throws BusFullException, InvalidInputException {
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                tomorrow(),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                250.0,
                10);
        trip.sell("Fictional Passenger", "0911000001", new TelebirrPayment(), "0900000011");

        HashMap<String, Trip> trips = new HashMap<>();
        trips.put(trip.getId(), trip);
        return trips;
    }

    @Test
    public void testFoundByNamePhoneAndDate() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Fictional Passenger", "0911000001", tomorrow());

        assertEquals(1, results.size());
        assertEquals("Fictional Passenger", results.get(0).getTicket().getPassengerName());
        assertEquals("B101", results.get(0).getTrip().getBusCode());
    }

    @Test
    public void testNameMatchIgnoresCaseAndExtraSpaces() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "  fictional   PASSENGER  ", " 0911000001 ", tomorrow());

        assertEquals(1, results.size());
    }

    @Test
    public void testWrongNameReturnsNothing() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Other Person", "0911000001", tomorrow());

        assertTrue(results.isEmpty());
    }

    @Test
    public void testWrongPhoneReturnsNothing() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Fictional Passenger", "0999999999", tomorrow());

        assertTrue(results.isEmpty());
    }

    @Test
    public void testWrongDateReturnsNothing() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Fictional Passenger", "0911000001", tomorrow().plusDays(1));

        assertTrue(results.isEmpty());
    }

    @Test
    public void testTwoTicketsForSamePersonOnSameDateReturnTwoMatches()
            throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();
        Trip secondTrip = new Trip(
                "B102",
                "Addis Ababa",
                "Hawassa",
                tomorrow(),
                LocalTime.of(14, 0),
                LocalTime.of(19, 0),
                400.0,
                10);
        secondTrip.sell("Fictional Passenger", "0911000001", new TelebirrPayment(), "0900000012");
        trips.put(secondTrip.getId(), secondTrip);

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Fictional Passenger", "0911000001", tomorrow());

        assertEquals(2, results.size());
    }

    @Test
    public void testFinishedTripTicketIsNotReturned() throws BusFullException, InvalidInputException {
        HashMap<String, Trip> trips = createSampleTrips();
        Trip trip = trips.values().iterator().next();
        trip.finish();

        List<TicketFinder.Result> results =
                TicketFinder.find(trips, "Fictional Passenger", "0911000001", tomorrow());

        assertTrue(results.isEmpty());
    }
}
