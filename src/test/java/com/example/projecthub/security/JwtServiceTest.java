package com.example.projecthub.security;

import com.example.projecthub.user.domain.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import io.jsonwebtoken.security.SignatureException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private SecretKey secretKey;
    private long expTime;

    @Test
    @DisplayName("should throw ExpiredJwtException when token expiration is equal to current time")
    void shouldThrowExpiredJwtException_whenTokenExpirationIsNow() throws InterruptedException {
        expTime = 1;

        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        JwtService jwtService = new JwtService("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==", expTime);

        String token = jwtService.generateToken(user.getEmail());

        Thread.sleep(expTime);

        assertThrows(JwtException.class, () -> {
            jwtService.getUsername(token);
        });
    }

    @Test
    @DisplayName("should be valid shortly after creation when token expiration is very small")
    void shouldBeValidShortlyAfterCreation_whenTokenExpirationIsTiny() throws InterruptedException {
        expTime = 5000;

        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        JwtService jwtService = new JwtService("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==", expTime);

        String token = jwtService.generateToken(user.getEmail());

        Thread.sleep(expTime - 1000);

        assertDoesNotThrow(() -> {
            jwtService.getUsername(token);
        });
    }

    @Test
    void generateToken_returnsTokenContainsUsername() {
        expTime = 3600000;

        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        JwtService jwtService = new JwtService("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==", expTime);
        byte[] secretKeyBytes = Decoders.BASE64.decode("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==");
        secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        String token = jwtService.generateToken(user.getEmail());
        assertNotNull(token);

        Date exp = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getExpiration();
        long difference = exp.getTime() - System.currentTimeMillis();
        assertTrue(difference > 0 && (difference <= (expTime + 5000)));

        String username = jwtService.getUsername(token);

        assertNotNull(username);
        assertEquals(user.getEmail(), username);
    }

    @Test
    @DisplayName("should throw exception or return null when token has empty or null username")
    void shouldReturnNull_whenTokenHasEmptyOrNullUsername() {
        expTime = 3600000;

        JwtService jwtService = new JwtService("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==", expTime);
        byte[] secretKeyBytes = Decoders.BASE64.decode("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==");
        secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        String token = jwtService.generateToken("");
        assertNotNull(token);
        String username = jwtService.getUsername(token);
        assertNull(username);
    }

    @Test
    @DisplayName("should throw SignatureException when token signature is tampered")
    void shouldThrowSignatureException_whenTokenSignatureTampered() {
        expTime = 3600000;

        User user = new User("user@example.com", "123456789", "FirstName", "LastName", "DisplayName");

        JwtService jwtService = new JwtService("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==", expTime);
        byte[] secretKeyBytes = Decoders.BASE64.decode("gMQI3sTgoxV4KBJPtDwJ3Gxv2ti3Rt8r37H0KN1pDq+lND4W0gU9iMyV+dsOSCdn6WHV5Df2kKdUlM8uAqwFYg==");
        secretKey = Keys.hmacShaKeyFor(secretKeyBytes);

        String token = jwtService.generateToken(user.getEmail());
        assertNotNull(token);
        assertThrows(SignatureException.class, () -> jwtService.getUsername(token + "e"));
    }
}