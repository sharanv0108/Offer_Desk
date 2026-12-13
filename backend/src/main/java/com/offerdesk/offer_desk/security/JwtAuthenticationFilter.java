package com.offerdesk.offer_desk.security;

import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

// Runs on every request: reads "Authorization: Bearer <token>" and, if valid, logs the user in.
// Not a @Component on purpose: SecurityConfig creates it, so it is not registered twice.
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String JWT_REJECTED_ATTR = "offerdesk.jwtRejected";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AuditLogger auditLogger;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            AuditLogger auditLogger) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.auditLogger = auditLogger;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                String username = jwtService.extractUsername(token);
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails user = userDetailsService.loadUserByUsername(username);
                    if (jwtService.isTokenValid(token, user.getUsername())) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        user, null, user.getAuthorities());
                        authentication.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    } else {
                        markJwtRejected(request);
                    }
                }
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
                markJwtRejected(request);
            }
        }
        chain.doFilter(request, response);
    }

    private void markJwtRejected(HttpServletRequest request) {
        if (request.getAttribute(JWT_REJECTED_ATTR) == null) {
            request.setAttribute(JWT_REJECTED_ATTR, Boolean.TRUE);
            auditLogger.record(
                    AuditEvent.JWT_REJECTED,
                    AuditOutcome.FAILURE,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    AuditReason.INVALID_JWT);
        }
    }
}
