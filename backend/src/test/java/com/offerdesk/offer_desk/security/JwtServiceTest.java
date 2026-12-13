package com.offerdesk.offer_desk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.offerdesk.offer_desk.support.TestData;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    // Base64 secrets, each decoding to at least 32 bytes
    private static final String SECRET =
            "dW5pdC10ZXN0LW9mZmVyLWRlc2stand0LXNlY3JldC1hdC1sZWFzdC0zMi1jaGFyYWN0ZXJz";
    private static final String OTHER_SECRET =
            "b3RoZXItdW5pdC10ZXN0LW9mZmVyLWRlc2stand0LXNlY3JldC1hdC1sZWFzdC0zMi1jaGFyYWN0ZXJz";

    @Test
    void generatedTokenCanBeValidatedForTheSameUser() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000);

        String token = jwtService.generateToken(TestData.USERNAME);

        assertThat(jwtService.extractUsername(token)).isEqualTo(TestData.USERNAME);
        assertThat(jwtService.isTokenValid(token, TestData.USERNAME)).isTrue();
    }

    @Test
    void tokenOnlyCarriesSubjectAndTimestamps() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000);

        Claims claims = parse(jwtService.generateToken(TestData.USERNAME));

        assertThat(claims.getSubject()).isEqualTo(TestData.USERNAME);
        assertThat(claims.get("role")).isNull();
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(new Date());
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtService signer = new JwtService(OTHER_SECRET, 3_600_000);
        JwtService verifier = new JwtService(SECRET, 3_600_000);

        String token = signer.generateToken(TestData.USERNAME);

        assertThatThrownBy(() -> verifier.extractUsername(token)).isInstanceOf(JwtException.class);
        assertThat(verifier.isTokenValid(token, TestData.USERNAME)).isFalse();
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService jwtService = new JwtService(SECRET, -1_000);

        String token = jwtService.generateToken(TestData.USERNAME);

        assertThatThrownBy(() -> jwtService.extractUsername(token))
                .isInstanceOf(ExpiredJwtException.class);
        assertThat(jwtService.isTokenValid(token, TestData.USERNAME)).isFalse();
    }

    @Test
    void tokenIsNotValidForAnotherUser() {
        JwtService jwtService = new JwtService(SECRET, 3_600_000);

        String token = jwtService.generateToken(TestData.USERNAME);

        assertThat(jwtService.isTokenValid(token, "other.admin")).isFalse();
    }

    @Test
    void expirationSecondsReflectConfiguredMilliseconds() {
        assertThat(new JwtService(SECRET, 1_800_000).getExpirationSeconds()).isEqualTo(1800);
    }

    @Test
    void shortSecretIsRejectedAtStartup() {
        // "dG9vLXNob3J0" is Base64 for "too-short" (9 bytes)
        assertThatThrownBy(() -> new JwtService("dG9vLXNob3J0", 3_600_000))
                .isInstanceOf(RuntimeException.class);
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
