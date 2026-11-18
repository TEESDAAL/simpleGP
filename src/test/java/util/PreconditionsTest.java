package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PreconditionsTest {
    @Test
    public void testEnsureTrueWithTrueCondition() {
        // Should not throw
        Preconditions.ensureTrue(true, "Condition should be true");
    }

    @Test
    public void testEnsureTrueWithFalseCondition() {
        assertThrows(IllegalArgumentException.class,
            () -> Preconditions.ensureTrue(false, "Expected true but got false"));
    }


    @Test
    public void testEnsureTrueErrorMessageIncluded() {
        final String customMessage = "Custom error message";
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> Preconditions.ensureTrue(false, customMessage));
        assertTrue(error.getMessage().contains(customMessage));
    }

    @Test
    public void testEnsureFalseWithFalseCondition() {
        // Should not throw
        Preconditions.ensureFalse(false, "Condition should be false");
    }

    @Test
    public void testEnsureFalseWithTrueCondition() {
        assertThrows(IllegalArgumentException.class,
            () -> Preconditions.ensureFalse(true, "Expected false but got true"));
    }



    @Test
    public void testEnsureFalseErrorMessageIncluded() {
        final String customMessage = "Custom false message";
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> Preconditions.ensureFalse(true, customMessage));
        assertTrue(error.getMessage().contains(customMessage));
    }

    @Test
    public void testEnsureFalseWithNullMessage() {
        // Null message should still work
        assertThrows(IllegalArgumentException.class,
            () -> Preconditions.ensureFalse(true, null));
    }


    @Test
    public void testAssertTrueAndEnsureFalseTogether() {
        Preconditions.ensureTrue(true, "Should be true");
        Preconditions.ensureFalse(false, "Negation should be false");
    }

}
