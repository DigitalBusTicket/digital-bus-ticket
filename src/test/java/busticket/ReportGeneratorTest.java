package busticket;

import busticket.exceptions.BusFullException;
import busticket.exceptions.InvalidInputException;
import busticket.exceptions.InvalidTicketException;
import busticket.model.Ticket;
import busticket.model.Trip;
import busticket.payment.TelebirrPayment;
import busticket.util.ReportGenerator;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for ReportGenerator trip summaries and CSV export.
public class ReportGeneratorTest {

    @Test
    public void testTotalsMatchSampleAndCsvFileCreated()
            throws BusFullException, InvalidInputException, InvalidTicketException, IOException {
        Trip trip = new Trip(
                "B101",
                "Addis Ababa",
                "Hawassa",
                LocalDate.now().plusDays(1),
                LocalTime.of(7, 30),
                LocalTime.of(12, 0),
                150.0,
                3);

        Ticket t1 = trip.sell("Fake One", "0911223344", new TelebirrPayment(), "0900000002");
        trip.sell("Fake Two", "0711223344", new TelebirrPayment(), "0900000002");
        trip.checkIn(t1.getReference());

        HashMap<String, Trip> trips = new HashMap<>();
        trips.put(trip.getId(), trip);

        ReportGenerator generator = new ReportGenerator(trips);

        assertEquals(2, generator.bookedSeatsPerTrip().get(trip.getId()));
        assertEquals(1, generator.boardedCountPerTrip().get(trip.getId()));
        assertEquals(300.0, generator.revenuePerTrip().get(trip.getId()), 0.001);

        String fileName = "test_v2_report.csv";
        File reportFile = new File("reports", fileName);
        try {
            generator.exportToCSV(fileName);
            assertTrue(reportFile.exists());

            String content = Files.readString(reportFile.toPath());
            assertTrue(content.contains("tripId,busCode,route,date,departure,bookedSeats,boardedCount,revenue"));
            assertTrue(content.contains(trip.getId() + ",B101,Addis Ababa - Hawassa,"));
            assertTrue(content.contains(",2,1,300.00"));
        } finally {
            if (reportFile.exists()) {
                reportFile.delete();
            }
        }
    }
}
