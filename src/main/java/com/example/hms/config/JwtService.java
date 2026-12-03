package com.example.hms.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Cryptographic utility service responsible for issuing, parsing, and validating
 * HMAC-SHA signed JSON Web Tokens (JWTs) for stateless API authentication.
 *
 * @author Deepanwitha
 */
@Service
public class JwtService {

    /** Base64-encoded HMAC secret injected from {@code jwt.secret}. */
    @Value("${jwt.secret}")
    private String encodedSecretKey;

    /** Access token lifetime in milliseconds injected from {@code jwt.expiration}. */
    @Value("${jwt.expiration}")
    private long tokenValidityMillis;

    private SecretKey buildSigningKey() {
        byte[] decodedSecretBytes = Decoders.BASE64.decode(encodedSecretKey);
        return Keys.hmacShaKeyFor(decodedSecretBytes);
    }

    /**
     * Issues a signed JWT whose subject identifies the authenticated user's email.
     *
     * @param userEmail authenticated user's email address
     * @return compact serialized JWT string
     */
    public String issueAccessToken(String userEmail) {
        Date issuedAtTimestamp = new Date();
        Date expirationTimestamp = new Date(issuedAtTimestamp.getTime() + tokenValidityMillis);

        return Jwts.builder()
                .subject(userEmail)
                .issuedAt(issuedAtTimestamp)
                .expiration(expirationTimestamp)
                .signWith(buildSigningKey())
                .compact();
    }

    /**
     * Extracts the subject email claim from a signed JWT after signature verification.
     *
     * @param jwtToken compact serialized JWT string
     * @return email subject stored in the token
     */
    public String extractSubjectEmail(String jwtToken) {
        return parseSignedClaims(jwtToken).getSubject();
    }

    /**
     * Validates that a JWT has a valid signature, matches the expected user email,
     * and has not expired. Invalid or malformed tokens fail closed by returning {@code false}.
     *
     * @param jwtToken      compact serialized JWT string
     * @param expectedEmail expected user email subject
     * @return {@code true} if the token is authentic and unexpired for {@code expectedEmail}
     */
    public boolean validateAccessToken(String jwtToken, String expectedEmail) {
        try {
            Claims tokenClaims = parseSignedClaims(jwtToken);
            String tokenSubjectEmail = tokenClaims.getSubject();
            Date expirationTimestamp = tokenClaims.getExpiration();

            return expectedEmail.equals(tokenSubjectEmail)
                    && expirationTimestamp != null
                    && !expirationTimestamp.before(new Date());
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    private Claims parseSignedClaims(String jwtToken) {
        return Jwts.parser()
                .verifyWith(buildSigningKey())
                .build()
                .parseSignedClaims(jwtToken)
                .getPayload();
    }
}
