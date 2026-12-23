package io.github.higur.helpdesk.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProfileTest {

    @Test
    void profilesHaveExpectedCodesAndDescriptions() {
        assertEquals(0, Profile.ADMIN.getCode());
        assertEquals("ROLE_ADMIN", Profile.ADMIN.getDescription());
        assertEquals(1, Profile.CUSTOMER.getCode());
        assertEquals("ROLE_CUSTOMER", Profile.CUSTOMER.getDescription());
        assertEquals(2, Profile.TECHNICIAN.getCode());
        assertEquals("ROLE_TECHNICIAN", Profile.TECHNICIAN.getDescription());
    }

    @Test
    void toEnumWithAdminCodeReturnsAdmin() {
        assertEquals(Profile.ADMIN, Profile.toEnum(0));
    }

    @Test
    void toEnumWithCustomerCodeReturnsCustomer() {
        assertEquals(Profile.CUSTOMER, Profile.toEnum(1));
    }

    @Test
    void toEnumWithTechnicianCodeReturnsTechnician() {
        assertEquals(Profile.TECHNICIAN, Profile.toEnum(2));
    }

    @Test
    void toEnumWithNullCodeReturnsNull() {
        assertNull(Profile.toEnum(null));
    }

    @Test
    void toEnumWithInvalidCodeThrowsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Profile.toEnum(99)
        );

        assertEquals("Invalid profile", exception.getMessage());
    }
}
