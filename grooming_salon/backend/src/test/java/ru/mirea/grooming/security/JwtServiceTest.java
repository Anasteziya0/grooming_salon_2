package ru.mirea.grooming.security;
import org.junit.jupiter.api.Test; import java.util.UUID; import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest {
 @Test void issuedTokenContainsUserId(){JwtService service=new JwtService("test-secret-that-is-long-enough-for-hmac-sha-256",15);UUID id=UUID.randomUUID();String token=service.issue(id,"admin@grooming.local","ADMIN");assertEquals(id,service.userId(token));}
 @Test void invalidTokenIsRejected(){JwtService service=new JwtService("test-secret-that-is-long-enough-for-hmac-sha-256",15);assertThrows(Exception.class,()->service.userId("not-a-jwt"));}
}
