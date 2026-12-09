package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.offerdesk.offer_desk.admin.AdminRole;
import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.auth.security.AdminUserDetails;
import com.offerdesk.offer_desk.auth.security.JwtService;
import com.offerdesk.offer_desk.support.TestData;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "unit-test-offer-desk-jwt-secret-at-least-32-characters";
    private static final String OTHER_SECRET =
            "other-unit-test-offer-desk-jwt-secret-at-least-32-characters";
    private static final String ISSUER = "offer-desk";

    @Test
    void generatedTokenCanBeValidatedForTheSameAdmin() {
        AdminUser admin = admin();
        JwtService jwtService = new JwtService(SECRET, 60, ISSUER);

        String token = jwtService.generateToken(admin);

        assertThat(jwtService.extractEmail(token)).isEqualTo(admin.getEmail());
        assertThat(jwtService.isTokenValid(token, new AdminUserDetails(admin))).isTrue();
    }

    @Test
    void tokenContainsExpectedClaims() {
        AdminUser admin = admin();
        JwtService jwtService = new JwtService(SECRET, 60, ISSUER);

        String token = jwtService.generateToken(admin);
        Claims claims = parse(token);

        assertThat(claims.getSubject()).isEqualTo(admin.getEmail());
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
        assertThat(claims.get("name", String.class)).isEqualTo(admin.getFullName());
        assertThat(claims.getIssuer()).isEqualTo(ISSUER);
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isAfter(new Date());
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        AdminUser admin = admin();
        JwtService signer = new JwtService(OTHER_SECRET, 60, ISSUER);
        JwtService verifier = new JwtService(SECRET, 60, ISSUER);

        String token = signer.generateToken(admin);

        assertThatThrownBy(() -> verifier.extractEmail(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() {
        AdminUser admin = admin();
        JwtService signer = new JwtService(SECRET, 60, "another-issuer");
        JwtService verifier = new JwtService(SECRET, 60, ISSUER);

        String token = signer.generateToken(admin);

        assertThatThrownBy(() -> verifier.extractEmail(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        AdminUser admin = admin();
        JwtService jwtService = new JwtService(SECRET, -1, ISSUER);

        String token = jwtService.generateToken(admin);

        assertThatThrownBy(() -> jwtService.extractEmail(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tokenIsNotValidForAnotherUser() {
        AdminUser admin = admin();
        AdminUser other =
                TestData.admin().id(2L).email("other@offerdesk.local").build();
        JwtService jwtService = new JwtService(SECRET, 60, ISSUER);

        String token = jwtService.generateToken(admin);

        assertThat(jwtService.isTokenValid(token, new AdminUserDetails(other))).isFalse();
    }

    @Test
    void expirationSecondsReflectConfiguredMinutes() {
        assertThat(new JwtService(SECRET, 30, ISSUER).getExpirationSeconds()).isEqualTo(1800);
    }

    @Test
    void shortSecretIsRejectedAtStartup() {
        assertThatThrownBy(() -> new JwtService("too-short", 60, ISSUER))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 32 characters");
    }

    private Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private AdminUser admin() {
        return TestData.admin()
                .id(1L)
                .email("admin@offerdesk.local")
                .passwordHash("not-used")
                .lastLoginAt(Instant.now())
                .build();
    }
}
