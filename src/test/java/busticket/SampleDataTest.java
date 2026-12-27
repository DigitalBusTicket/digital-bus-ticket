package busticket;

import busticket.exceptions.InvalidInputException;
import busticket.model.Administrator;
import busticket.model.Bus;
import busticket.model.Driver;
import busticket.model.Trip;
import busticket.model.User;
import busticket.util.PasswordUtil;
import busticket.util.SampleData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for SampleData seed counts, driver-bus links, starter passwords, and trip validity.
public class SampleDataTest {

    @Test
    public void testSeedCreatesExpectedUsersBusesAndTrips() throws InvalidInputException {
        SampleData.SeedBundle bundle = SampleData.createSeedBundle();
        Map<String, User> users = bundle.getUsers();
        Map<String, Bus> buses = bundle.getBuses();
        Map<String, Trip> trips = bundle.getTrips();
        Map<String, String> passwords = bundle.getPlainPasswords();

        assertEquals("admin123", passwords.get("admin"));
        assertEquals("dri1", passwords.get("driver1"));
        assertEquals("dri2", passwords.get("driver2"));
        assertEquals("dri3", passwords.get("driver3"));
        assertEquals("dri4", passwords.get("driver4"));
        assertEquals("dri5", passwords.get("driver5"));

        int adminCount = 0;
        int driverCount = 0;
        for (User user : users.values()) {
            assertFalse(user.getName().toLowerCase().contains("fake"));
            String plain = passwords.get(user.getUsername());
            assertNotNull(plain);
            assertTrue(PasswordUtil.matches(plain, user.getPasswordHash()));

            if (user instanceof Administrator) {
                adminCount++;
            } else if (user instanceof Driver) {
                driverCount++;
                Driver driver = (Driver) user;
                Bus linkedBus = buses.get(driver.getBusCode());
                assertNotNull(linkedBus);
                assertEquals(driver.getUsername(), linkedBus.getDriverUsername());
            }
        }

        assertEquals(1, adminCount);
        assertEquals(5, driverCount);
        assertEquals(5, buses.size());
        assertEquals(6, trips.size());

        int overnightCount = 0;
        boolean hasGojam = false;
        List<Trip> allTrips = new ArrayList<>(trips.values());
        for (int i = 0; i < allTrips.size(); i++) {
            Trip trip = allTrips.get(i);
            assertEquals("Addis Ababa", trip.getOrigin());
            if ("Gojam".equals(trip.getDestination())) {
                hasGojam = true;
            }
            Trip.validateSchedule(trip.getDeparture(), trip.getExpectedArrival(), trip.isArrivesNextDay());
            if (trip.isArrivesNextDay()) {
                overnightCount++;
            }
            List<Trip> others = new ArrayList<>();
            for (int j = 0; j < allTrips.size(); j++) {
                if (i != j) {
                    others.add(allTrips.get(j));
                }
            }
            assertFalse(Trip.hasOverlap(
                    others,
                    trip.getBusCode(),
                    trip.getDate(),
                    trip.getDeparture(),
                    trip.getExpectedArrival(),
                    trip.isArrivesNextDay()));
        }
        assertTrue(hasGojam);
        assertTrue(overnightCount >= 2);
    }
}
