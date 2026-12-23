package io.github.higur.helpdesk.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JWTUtilsTest {

    private JWTUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JWTUtils();
        ReflectionTestUtils.setField(jwtUtils, "EXPIRATION", 60000L);
        ReflectionTestUtils.setField(jwtUtils, "SECRET", "test-secret-key");
    }

    @Test
    void generateTokenCreatesValidTokenWithUsernameAsSubject() {
        String token = jwtUtils.generateToken("higor@email.com");

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(jwtUtils.validToken(token));
        assertEquals("higor@email.com", jwtUtils.getUsername(token));
    }

    @Test
    void validTokenReturnsFalseForMalformedToken() {
        assertFalse(jwtUtils.validToken("not-a-jwt-token"));
        assertNull(jwtUtils.getUsername("not-a-jwt-token"));
    }

    @Test
    void validTokenReturnsFalseForTamperedToken() {
        String token = jwtUtils.generateToken("higor@email.com");
        // Tamper with the first signature character. The last base64url
        // character may carry only padding bits, so changing it does not
        // always change the decoded signature and made this test flaky.
        int signatureStart = token.lastIndexOf('.') + 1;
        char firstSignatureCharacter = token.charAt(signatureStart);
        char replacement = firstSignatureCharacter == 'a' ? 'b' : 'a';
        String tamperedToken = token.substring(0, signatureStart)
                + replacement
                + token.substring(signatureStart + 1);

        assertFalse(jwtUtils.validToken(tamperedToken));
        assertNull(jwtUtils.getUsername(tamperedToken));
    }

    @Test
    void validTokenReturnsFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtUtils, "EXPIRATION", -1000L);
        String expiredToken = jwtUtils.generateToken("higor@email.com");

        assertFalse(jwtUtils.validToken(expiredToken));
        assertNull(jwtUtils.getUsername(expiredToken));
    }

    @Test
    void validTokenReturnsFalseWhenSecretDoesNotMatch() {
        String token = jwtUtils.generateToken("higor@email.com");
        ReflectionTestUtils.setField(jwtUtils, "SECRET", "another-secret-key");

        assertFalse(jwtUtils.validToken(token));
        assertNull(jwtUtils.getUsername(token));
    }
}
