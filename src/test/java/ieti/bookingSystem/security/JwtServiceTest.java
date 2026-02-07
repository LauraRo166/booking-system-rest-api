package ieti.bookingSystem.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;
    private static final String SECRET_KEY = "dGhpcyBpcyBhIHZlcnkgc2VjdXJlIHNlY3JldCBrZXkgZm9yIGp3dCB0b2tlbiBnZW5lcmF0aW9uIHRlc3Q=";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET_KEY);
        userDetails = new User("test@example.com", "password123", new ArrayList<>());
    }

    @Test
    @DisplayName("Should generate token successfully")
    void generateToken_Success() {
        String token = jwtService.generateToken(userDetails);
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    @DisplayName("Should extract username from token")
    void extractUsername_Success() {
        String token = jwtService.generateToken(userDetails);
        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("test@example.com", extractedUsername);
    }

    @Test
    @DisplayName("Should extract expiration date from token")
    void extractExpiration_Success() {
        String token = jwtService.generateToken(userDetails);
        Date expiration = jwtService.extractExpiration(token);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    @DisplayName("Should validate token successfully")
    void validateToken_Success() {
        String token = jwtService.generateToken(userDetails);
        Boolean isValid = jwtService.validateToken(token, userDetails);
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should throw exception for malformed token")
    void validateToken_MalformedToken() {
        String malformedToken = "invalid.token.here";
        assertThrows(Exception.class, () -> jwtService.extractUsername(malformedToken));
    }

    @Test
    @DisplayName("Should extract issued at claim correctly")
    void extractClaim_IssuedAt() {
        long before = System.currentTimeMillis();
        String token = jwtService.generateToken(userDetails);
        Date issuedAt = jwtService.extractClaim(token, claims -> claims.getIssuedAt());
        assertNotNull(issuedAt);
        assertTrue(issuedAt.getTime() >= before - 1000);
    }
}
