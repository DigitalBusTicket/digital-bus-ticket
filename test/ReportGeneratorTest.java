import exceptions.BusFullException;
import model.Bus;
import model.Route;
import org.junit.jupiter.api.Test;
import payment.TelebirrPayment;
import util.ReportGenerator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

// JUnit 5 tests for ReportGenerator totals and CSV export.
public class ReportGeneratorTest {

    @Test
    public void testReportTotalsAndExportToCSV() throws BusFullException, IOException {
        Bus bus = new Bus("B101", "AA-12345", new Route("Addis Ababa", "Adama"), 100.0, 3);
        bus.sellTicket("P1", "0911223344", new TelebirrPayment());
        bus.sellTicket("P2", "0711223344", new TelebirrPayment());

        HashMap<String, Bus> buses = new HashMap<>();
        buses.put(bus.getCode(), bus);

        ReportGenerator generator = new ReportGenerator(buses);

        assertEquals(2, generator.ticketsPerBus().get("B101"));
        assertEquals(200.0, generator.revenuePerBus().get("B101"));
        assertEquals(2, generator.seatUsage().get("B101"));

        String fileName = "test_report.csv";
        File reportFile = new File("reports", fileName);
        try {
            generator.exportToCSV(fileName);
            assertTrue(reportFile.exists());

            String content = Files.readString(reportFile.toPath());
            assertTrue(content.contains("busCode,route,ticketsSold,revenue,seatsInUse,capacity"));
            assertTrue(content.contains("B101,Addis Ababa - Adama,2,200.00,2,3"));
        } finally {
            if (reportFile.exists()) {
                reportFile.delete();
            }
        }
    }
}
