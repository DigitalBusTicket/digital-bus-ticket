package busticket;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.model.Bus;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.payment.TelebirrPayment;
import busticket.util.FileManager;
import busticket.util.TimeFormat;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for Trip sales, check-in, overnight validation, cancellation, city cleanup, and double booking.
public class TripTest {

    private Trip createActiveWindowTrip(int capacity) {
        LocalDateTime dep = TimeFormat.nowEat().plusMinutes(30);
        LocalDateTime arr = dep.plusHours(2);
        boolean nextDay = !arr.toLocalDate().equals(dep.toLocalDate());
        return new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                dep.toLocalDate(),
                dep.toLocalTime(),
                arr.toLocalTime(),
                nextDay,
                200.0,
                capacity);
    }

    @Test
    public void testSellUntilFullThenThrowsBusFullException() throws BusFullException, InvalidInputException {
        Trip trip = createActiveWindowTrip(2);

        Ticket t1 = trip.sell("Fictional Passenger One", "0911223344", new TelebirrPayment(), "0900000002");
        Ticket t2 = trip.sell("Fictional Passenger Two", "0711223344", new TelebirrPayment(), "0900000002");

        assertNotNull(t1);
        assertNotNull(t2);
        assertEquals(1, t1.getSeatNumber());
        assertEquals(2, t2.getSeatNumber());
        assertTrue(trip.isFull());
        assertEquals(0, trip.getFreeSeats());

        assertThrows(BusFullException.class, () ->
                trip.sell("Fictional Passenger Three", "0922334455", new TelebirrPayment(), "0900000002"));
    }

    @Test
    public void testEmptyNameThrowsInvalidInputException() {
        Trip trip = createActiveWindowTrip(2);

        assertThrows(InvalidInputException.class, () ->
                trip.sell("   ", "0911223344", new TelebirrPayment(), "0900000002"));
        assertEquals(2, trip.getFreeSeats());
    }

    @Test
    public void testFailedPaymentCreatesNoTicketAndKeepsSeatFree() {
        Trip trip = createActiveWindowTrip(2);

        assertThrows(InvalidInputException.class, () ->
                trip.sell("Fictional Passenger", "12345", new TelebirrPayment(), "0900000002"));
        assertEquals(0, trip.getTickets().size());
        assertEquals(2, trip.getFreeSeats());
    }

    @Test
    public void testCheckInInsideWindowThenAgainThrowsInvalidTicketException()
            throws BusFullException, InvalidInputException, InvalidTicketException {
        Trip trip = createActiveWindowTrip(2);
        Ticket ticket = trip.sell("Fictional Passenger", "0911223344", new TelebirrPayment(), "0900000002");

        Ticket checked = trip.checkIn(ticket.getReference());
        assertTrue(checked.isBoarded());
        assertEquals("BOARDED", checked.getStatus());

        assertThrows(InvalidTicketException.class, () -> trip.checkIn(ticket.getReference()));
    }

    @Test
    public void testCheckInTooEarlyIsRejected() throws BusFullException, InvalidInputException {
        LocalDateTime dep = TimeFormat.nowEat().plusHours(6);
        LocalDateTime arr = dep.plusHours(2);
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                dep.toLocalDate(),
                dep.toLocalTime(),
                arr.toLocalTime(),
                !arr.toLocalDate().equals(dep.toLocalDate()),
                200.0,
                2);
        Ticket ticket = trip.sell("Fictional Passenger", "0911223344", new TelebirrPayment(), "0900000002");

        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () ->
                trip.checkIn(ticket.getReference()));
        assertTrue(ex.getMessage().startsWith("Check-in opens 3 hours before departure, at "));
    }

    @Test
    public void testCheckInOnFinishedTripIsRejected() throws BusFullException, InvalidInputException {
        Trip trip = createActiveWindowTrip(2);
        Ticket ticket = trip.sell("Fictional Passenger", "0911223344", new TelebirrPayment(), "0900000002");
        trip.finish();

        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () ->
                trip.checkIn(ticket.getReference()));
        assertEquals("This trip is finished", ex.getMessage());
    }

    @Test
    public void testPastDateScheduledTripIsNotFinishedAutomatically()
            throws BusFullException, InvalidInputException, InvalidTicketException {
        LocalDate yesterday = TimeFormat.nowEat().toLocalDate().minusDays(1);
        Trip pastTrip = new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                yesterday,
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                false,
                200.0,
                2);
        Ticket ticket = pastTrip.sell("Fictional Passenger", "0911223344", new TelebirrPayment(), "0900000002");

        assertEquals("SCHEDULED", pastTrip.getStatus());
        Ticket checked = pastTrip.checkIn(ticket.getReference());
        assertTrue(checked.isBoarded());
        assertEquals("SCHEDULED", pastTrip.getStatus());
    }

    @Test
    public void testUnknownReferenceThrowsInvalidTicketException() {
        Trip trip = createActiveWindowTrip(2);

        assertThrows(InvalidTicketException.class, () -> trip.checkIn("TKT-B101-010126-999"));
    }

    @Test
    public void testGetBoardedCountIsCorrect()
            throws BusFullException, InvalidInputException, InvalidTicketException {
        Trip trip = createActiveWindowTrip(3);
        Ticket t1 = trip.sell("Fictional One", "0911223344", new TelebirrPayment(), "0900000002");
        Ticket t2 = trip.sell("Fictional Two", "0711223344", new TelebirrPayment(), "0900000002");

        assertEquals(0, trip.getBoardedCount());

        trip.checkIn(t1.getReference());
        assertEquals(1, trip.getBoardedCount());

        trip.checkIn(t2.getReference());
        assertEquals(2, trip.getBoardedCount());
    }

    @Test
    public void testOvernightTripIsValid() throws InvalidInputException {
        LocalDate date = LocalDate.of(2026, 12, 28);
        Trip.validateSchedule(LocalTime.of(20, 0), LocalTime.of(5, 0), true);

        Trip overnight = new Trip("B103", "Addis Ababa", "Bahir Dar",
                date, LocalTime.of(20, 0), LocalTime.of(5, 0), true, 650.0, 40);

        assertTrue(overnight.isArrivesNextDay());
        assertEquals(LocalDate.of(2026, 12, 29), overnight.getArrivalDateTime().toLocalDate());
    }

    @Test
    public void testSameDayArrivalBeforeDepartureIsRejected() {
        InvalidInputException ex = assertThrows(InvalidInputException.class, () ->
                Trip.validateSchedule(LocalTime.of(14, 0), LocalTime.of(11, 0), false));
        assertEquals("Arrival must be after departure, or tick Arrives next day", ex.getMessage());
    }

    @Test
    public void testOverlapWithOvernightTripIsDetected() {
        LocalDate day1 = LocalDate.of(2026, 12, 28);
        LocalDate day2 = day1.plusDays(1);
        Trip overnight = new Trip("B103", "Addis Ababa", "Bahir Dar",
                day1, LocalTime.of(20, 0), LocalTime.of(5, 0), true, 650.0, 40);

        assertTrue(Trip.hasOverlap(
                List.of(overnight), "B103", day2, LocalTime.of(4, 0), LocalTime.of(8, 0), false));
        assertFalse(Trip.hasOverlap(
                List.of(overnight), "B103", day2, LocalTime.of(5, 0), LocalTime.of(9, 0), false));
    }

    @Test
    public void testOldCsvRowLoadsWithArrivesNextDayFalse() {
        HashMap<String, Bus> buses = new HashMap<>();
        buses.put("B101", new Bus("B101", "AA-10101", 45, "driver1"));

        String oldRow = "TB101-20261228-0800,B101,Addis Ababa,Adama,2026-12-28,08:00,10:00,250.0,SCHEDULED";
        Trip loaded = FileManager.parseTripLine(oldRow, buses);

        assertNotNull(loaded);
        assertFalse(loaded.isArrivesNextDay());
        assertEquals(LocalTime.of(8, 0), loaded.getDeparture());
        assertEquals(LocalTime.of(10, 0), loaded.getExpectedArrival());
    }

    @Test
    public void testCancelTripAllowedWithNoTicketsAndBlockedWithTickets()
            throws BusFullException, InvalidInputException {
        Trip emptyTrip = createActiveWindowTrip(5);
        emptyTrip.cancel();
        assertEquals("CANCELLED", emptyTrip.getStatus());

        Trip bookedTrip = createActiveWindowTrip(5);
        bookedTrip.sell("Fictional One", "0911223344", new TelebirrPayment(), "0900000001");
        bookedTrip.sell("Fictional Two", "0711223344", new TelebirrPayment(), "0900000001");

        InvalidInputException ex = assertThrows(InvalidInputException.class, bookedTrip::cancel);
        assertEquals("This trip has 2 tickets and cannot be cancelled", ex.getMessage());
        assertEquals("SCHEDULED", bookedTrip.getStatus());
    }

    @Test
    public void testCancelledTripExcludedFromSearchAndOverlap() throws InvalidInputException {
        LocalDateTime now = TimeFormat.nowEat();
        LocalDate tomorrow = now.toLocalDate().plusDays(1);
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Bale",
                tomorrow,
                LocalTime.of(9, 0),
                LocalTime.of(15, 0),
                500.0,
                30);

        assertTrue(trip.matchesSearch("  addis ", "bale", tomorrow, now));
        assertTrue(Trip.hasOverlap(
                List.of(trip), "B101", tomorrow, LocalTime.of(10, 0), LocalTime.of(12, 0), false));

        trip.cancel();

        assertFalse(trip.matchesSearch("addis", "bale", tomorrow, now));
        assertFalse(Trip.hasOverlap(
                List.of(trip), "B101", tomorrow, LocalTime.of(10, 0), LocalTime.of(12, 0), false));
    }

    @Test
    public void testCityNormalization() {
        assertEquals("Addis Ababa", Trip.cleanCity("  addis   ababa  "));
        assertEquals("Bale", Trip.cleanCity("bale"));
        assertEquals("Dire Dawa", Trip.cleanCity("DIRE  dawa"));
    }

    @Test
    public void testDoubleBookingCheckByPhone() throws BusFullException, InvalidInputException {
        Trip trip = createActiveWindowTrip(5);

        assertNull(trip.findTicketByPhone("0911223344"));

        Ticket first = trip.sell("Fictional Passenger", "0911223344", new TelebirrPayment(), "0900000001");
        Ticket found = trip.findTicketByPhone(" 0911223344 ");

        assertNotNull(found);
        assertEquals(first.getSeatNumber(), found.getSeatNumber());
        assertNull(trip.findTicketByPhone("0999999999"));
    }
}
