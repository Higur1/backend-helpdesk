package io.github.higur.helpdesk.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StatusTest {

    @Test
    void statusesHaveExpectedCodesAndDescriptions() {
        assertEquals(0, Status.OPEN.getCode());
        assertEquals("OPEN", Status.OPEN.getDescription());
        assertEquals(1, Status.PROCEEDING.getCode());
        assertEquals("PROCEEDING", Status.PROCEEDING.getDescription());
        assertEquals(2, Status.CLOSED.getCode());
        assertEquals("CLOSED", Status.CLOSED.getDescription());
    }

    @Test
    void toEnumWithOpenCodeReturnsOpen() {
        assertEquals(Status.OPEN, Status.toEnum(0));
    }

    @Test
    void toEnumWithProceedingCodeReturnsProceeding() {
        assertEquals(Status.PROCEEDING, Status.toEnum(1));
    }

    @Test
    void toEnumWithClosedCodeReturnsClosed() {
        assertEquals(Status.CLOSED, Status.toEnum(2));
    }

    @Test
    void toEnumWithNullCodeReturnsNull() {
        assertNull(Status.toEnum(null));
    }

    @Test
    void toEnumWithInvalidCodeThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Status.toEnum(99)
        );

        assertEquals("Invalid status", exception.getMessage());
    }
}
