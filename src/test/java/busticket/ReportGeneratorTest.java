package busticket;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.payment.TelebirrPayment;
import busticket.util.ReportGenerator;
import busticket.util.TimeFormat;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for ReportGenerator trip labels, total row calculation, and CSV export.
public class ReportGeneratorTest {

    @Test
    public void testTripLabelFormatting() {
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Adama",
                LocalDate.of(2026, 12, 28),
                LocalTime.of(6, 30),
                LocalTime.of(8, 30),
                150.0,
                30);

        assertEquals("Mon, 28 Dec 2026, 6:30 AM, Addis Ababa to Adama",
                ReportGenerator.formatTripLabel(trip));
    }

    @Test
    public void testTotalsMatchSampleAndTotalRowCalculatedAndCsvCreated()
            throws BusFullException, InvalidInputException, InvalidTicketException, IOException {
        LocalDateTime dep = TimeFormat.nowEat().minusMinutes(30);
        LocalDateTime arr = dep.plusHours(4);
        boolean nextDay = !arr.toLocalDate().equals(dep.toLocalDate());

        Trip trip1 = new Trip(
                "B101",
                "Addis Ababa",
                "Hawassa",
                dep.toLocalDate(),
                dep.toLocalTime(),
                arr.toLocalTime(),
                nextDay,
                150.0,
                3);
        Ticket t1 = trip1.sell("Fictional One", "0911223344", new TelebirrPayment(), "0900000002");
        trip1.sell("Fictional Two", "0711223344", new TelebirrPayment(), "0900000002");
        trip1.checkIn(t1.getReference());

        Trip trip2 = new Trip(
                "B102",
                "Addis Ababa",
                "Adama",
                dep.toLocalDate().plusDays(1),
                LocalTime.of(8, 0),
                LocalTime.of(10, 0),
                200.0,
                5);
        trip2.sell("Fictional Three", "0922334455", new TelebirrPayment(), "0900000012");

        HashMap<String, Trip> trips = new HashMap<>();
        trips.put(trip1.getId(), trip1);
        trips.put(trip2.getId(), trip2);

        ReportGenerator generator = new ReportGenerator(trips);

        assertEquals(2, generator.bookedSeatsPerTrip().get(trip1.getId()));
        assertEquals(1, generator.boardedCountPerTrip().get(trip1.getId()));
        assertEquals(300.0, generator.revenuePerTrip().get(trip1.getId()), 0.001);

        List<ReportGenerator.SalesRow> rows = generator.buildSalesRows();
        assertEquals(3, rows.size());
        ReportGenerator.SalesRow totalRow = rows.get(2);
        assertTrue(totalRow.isTotal());
        assertFalse(rows.get(0).isTotal());
        assertEquals("TOTAL", totalRow.getLabel());
        assertEquals(3, totalRow.getBooked());
        assertEquals(1, totalRow.getBoarded());
        assertEquals(500.0, totalRow.getRevenue(), 0.001);

        String fileName = "test_v2_report.csv";
        File reportFile = new File("reports", fileName);
        try {
            generator.exportToCSV(fileName);
            assertTrue(reportFile.exists());

            String content = Files.readString(reportFile.toPath());
            assertTrue(content.contains("tripId,busCode,route,date,departure,bookedSeats,boardedCount,revenue"));
            assertTrue(content.contains(trip1.getId() + ",B101,Addis Ababa - Hawassa,"));
            assertTrue(content.contains("TOTAL,,,,,3,1,500.00"));
        } finally {
            if (reportFile.exists()) {
                reportFile.delete();
            }
        }
    }
}
