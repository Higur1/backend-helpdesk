package io.github.higur.helpdesk.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PriorityTest {

    @Test
    void prioritiesHaveExpectedCodesAndDescriptions() {
        assertEquals(0, Priority.LOW.getCode());
        assertEquals("LOW", Priority.LOW.getDescription());
        assertEquals(1, Priority.MEDIUM.getCode());
        assertEquals("MEDIUM", Priority.MEDIUM.getDescription());
        assertEquals(2, Priority.HIGH.getCode());
        assertEquals("HIGH", Priority.HIGH.getDescription());
    }

    @Test
    void toEnumWithLowCodeReturnsLow() {
        assertEquals(Priority.LOW, Priority.toEnum(0));
    }

    @Test
    void toEnumWithMediumCodeReturnsMedium() {
        assertEquals(Priority.MEDIUM, Priority.toEnum(1));
    }

    @Test
    void toEnumWithHighCodeReturnsHigh() {
        assertEquals(Priority.HIGH, Priority.toEnum(2));
    }

    @Test
    void toEnumWithNullCodeReturnsNull() {
        assertNull(Priority.toEnum(null));
    }

    @Test
    void toEnumWithInvalidCodeThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Priority.toEnum(99)
        );

        assertEquals("Invalid priority", exception.getMessage());
    }
}
