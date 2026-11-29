import exceptions.BusFullException;
import exceptions.InvalidBusCodeException;
import exceptions.InvalidTicketException;
import model.Bus;
import model.Route;
import model.Ticket;
import org.junit.jupiter.api.Test;
import payment.TelebirrPayment;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

// JUnit 5 tests covering bus ticket sales, lookup, verification, reset, and failed payments.
public class BusTest {

    @Test
    public void testSellTicketWithFreeSeats() throws BusFullException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);

        Ticket ticket = bus.sellTicket("P1", "0911223344", new TelebirrPayment());

        assertNotNull(ticket);
        assertEquals(1, ticket.getSeatNumber());
        assertEquals("ACTIVE", ticket.getStatus());
        assertEquals(1, bus.getFreeSeats());
    }

    @Test
    public void testSellTicketOnFullBusThrowsException() throws BusFullException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);
        bus.sellTicket("P1", "0911223344", new TelebirrPayment());
        bus.sellTicket("P2", "0711223344", new TelebirrPayment());

        assertTrue(bus.isFull());
        assertThrows(BusFullException.class, () ->
                bus.sellTicket("P3", "0922334455", new TelebirrPayment()));
    }

    @Test
    public void testFindUnknownBusCodeThrowsException() {
        HashMap<String, Bus> buses = new HashMap<>();
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);
        buses.put(bus.getCode(), bus);

        assertThrows(InvalidBusCodeException.class, () -> Bus.find(buses, "XXXX"));
    }

    @Test
    public void testVerifyValidTicketThenVerifyAgainThrowsException()
            throws BusFullException, InvalidTicketException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);
        Ticket ticket = bus.sellTicket("P1", "0911223344", new TelebirrPayment());

        Ticket verified = bus.verifyTicket(ticket.getReference());
        assertTrue(verified.isUsed());

        assertThrows(InvalidTicketException.class, () ->
                bus.verifyTicket(ticket.getReference()));
    }

    @Test
    public void testResetTripFreesAllSeats() throws BusFullException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);
        Ticket t1 = bus.sellTicket("P1", "0911223344", new TelebirrPayment());
        Ticket t2 = bus.sellTicket("P2", "0711223344", new TelebirrPayment());

        bus.resetTrip();

        assertEquals(2, bus.getFreeSeats());
        assertFalse(bus.isFull());
        assertEquals("CLOSED", t1.getStatus());
        assertEquals("CLOSED", t2.getStatus());
    }

    @Test
    public void testFailedPaymentReturnsNullAndSeatStaysFree() throws BusFullException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 150.0, 2);

        Ticket ticket = bus.sellTicket("P1", "12345", new TelebirrPayment());

        assertNull(ticket);
        assertEquals(2, bus.getFreeSeats());
    }
}
