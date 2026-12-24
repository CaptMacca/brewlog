package brews.app.security.jwt;

import brews.app.config.JwtConfig;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Date;

/**
 * JwtProvider is responsible for generating and validating JWT tokens.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtProvider {

    private final JwtConfig jwtConfig;

    SecretKey key = io.jsonwebtoken.Jwts.SIG.HS256.key().build();

    /**
     * Generates a JWT token for the authenticated user.
     *
     * @param authentication The Authentication object representing the authenticated user
     * @return A JWT token as a String
     */
    public String generateJwtToken(Authentication authentication) {

        Authentication loggedInUser = SecurityContextHolder.getContext().getAuthentication();

        OffsetDateTime expirationDate = OffsetDateTime.now(Clock.systemDefaultZone()).plusSeconds(getJwtTokenExpiration());
        OffsetDateTime issuedAtDate = OffsetDateTime.now(Clock.systemDefaultZone());

        Claims claims = Jwts.claims()
          .subject(authentication.getName())
          .issuedAt(Date.from(issuedAtDate.toInstant()))
          .expiration(Date.from(expirationDate.toInstant()))
          .build();


        return Jwts.builder()
                .claims(claims)
                .signWith(key)
                .compact();
    }

    /**
     * Validates the JWT token and returns true if valid, false otherwise.
     * @param authToken The authentication token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(authToken);
            return true;
        } catch (SignatureException e ) {
            log.error("Invalid JWT signature -> Message: {} ", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token -> Message: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("Expired JWT token -> Message: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("Unsupported JWT token -> Message: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty -> Message: {}", e.getMessage());
        }

        return false;
    }

    /**
     * Extracts the username from the JWT token.
     * @param token The JWT token from which to extract the username
     * @return The username as a String
     */
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }

    /**
     * Returns the JWT token expiration time in seconds.
     * If the expiration time is not set in the configuration, it defaults to 86500 seconds (1 day).
     * @return The JWT token expiration time in seconds
     */
    private Integer getJwtTokenExpiration() {
        Integer expiration = this.jwtConfig.getJwtExpiration();
        int defaultJwtExpiration = 86500;
        return (expiration == null ? defaultJwtExpiration : expiration);
    }
}