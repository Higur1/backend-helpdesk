package io.github.higur.helpdesk.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "EXPIRATION_TIME=3600000",
                "JWT_SECRET=test-secret-for-security-integration-tests"
        }
)
@ActiveProfiles("test")
public class FlywayMigrationTest {

    @Autowired
    private Flyway flyway;

    @Test
    void initialMigrationIsApplied() {
        assertNotNull(flyway.info().current());
        assertEquals("1", flyway.info().current().getVersion().getVersion());
    }
}