package busticket;

import busticket.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit 5 tests for SHA-256 password hashing and verification.
public class PasswordUtilTest {

    @Test
    public void testMatchesRightAndWrongPassword() {
        String hash = PasswordUtil.hash("testpass123");

        assertNotEquals("testpass123", hash);
        assertTrue(PasswordUtil.matches("testpass123", hash));
        assertFalse(PasswordUtil.matches("wrongpass", hash));
        assertFalse(PasswordUtil.matches(null, hash));
    }
}
