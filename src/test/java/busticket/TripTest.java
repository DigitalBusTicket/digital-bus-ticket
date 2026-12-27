package busticket;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.payment.TelebirrPayment;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for Trip seat sales, validation, check-in, and boarding counts.
public class TripTest {

    private Trip createSmallTrip(int capacity) {
        return new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                LocalDate.now().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                200.0,
                capacity);
    }

    @Test
    public void testSellUntilFullThenThrowsBusFullException() throws BusFullException, InvalidInputException {
        Trip trip = createSmallTrip(2);

        Ticket t1 = trip.sell("Fake Passenger One", "0911223344", new TelebirrPayment(), "0900000002");
        Ticket t2 = trip.sell("Fake Passenger Two", "0711223344", new TelebirrPayment(), "0900000002");

        assertNotNull(t1);
        assertNotNull(t2);
        assertEquals(1, t1.getSeatNumber());
        assertEquals(2, t2.getSeatNumber());
        assertTrue(trip.isFull());
        assertEquals(0, trip.getFreeSeats());

        assertThrows(BusFullException.class, () ->
                trip.sell("Fake Passenger Three", "0922334455", new TelebirrPayment(), "0900000002"));
    }

    @Test
    public void testEmptyNameThrowsInvalidInputException() {
        Trip trip = createSmallTrip(2);

        assertThrows(InvalidInputException.class, () ->
                trip.sell("   ", "0911223344", new TelebirrPayment(), "0900000002"));
        assertEquals(2, trip.getFreeSeats());
    }

    @Test
    public void testFailedPaymentCreatesNoTicketAndKeepsSeatFree() {
        Trip trip = createSmallTrip(2);

        assertThrows(InvalidInputException.class, () ->
                trip.sell("Fake Passenger", "12345", new TelebirrPayment(), "0900000002"));
        assertEquals(0, trip.getTickets().size());
        assertEquals(2, trip.getFreeSeats());
    }

    @Test
    public void testCheckInValidThenCheckInAgainThrowsInvalidTicketException()
            throws BusFullException, InvalidInputException, InvalidTicketException {
        Trip trip = createSmallTrip(2);
        Ticket ticket = trip.sell("Fake Passenger", "0911223344", new TelebirrPayment(), "0900000002");

        Ticket checked = trip.checkIn(ticket.getReference());
        assertTrue(checked.isBoarded());
        assertEquals("BOARDED", checked.getStatus());

        assertThrows(InvalidTicketException.class, () -> trip.checkIn(ticket.getReference()));
    }

    @Test
    public void testUnknownReferenceThrowsInvalidTicketException() {
        Trip trip = createSmallTrip(2);

        assertThrows(InvalidTicketException.class, () -> trip.checkIn("TKT-B101-010126-999"));
    }

    @Test
    public void testGetBoardedCountIsCorrect()
            throws BusFullException, InvalidInputException, InvalidTicketException {
        Trip trip = createSmallTrip(3);
        Ticket t1 = trip.sell("Fake One", "0911223344", new TelebirrPayment(), "0900000002");
        Ticket t2 = trip.sell("Fake Two", "0711223344", new TelebirrPayment(), "0900000002");

        assertEquals(0, trip.getBoardedCount());

        trip.checkIn(t1.getReference());
        assertEquals(1, trip.getBoardedCount());

        trip.checkIn(t2.getReference());
        assertEquals(2, trip.getBoardedCount());
    }
}
