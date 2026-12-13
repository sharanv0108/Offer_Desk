package com.offerdesk.offer_desk.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class HttpAccessLoggingFilter extends OncePerRequestFilter {

    private static final Logger ACCESS_LOG =
            LoggerFactory.getLogger("offerdesk.access");

    private static final String REQUEST_ID_KEY = "requestId";
    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = applicationPath(request);
        return !path.equals("/api") && !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString();
        String previousRequestId = MDC.get(REQUEST_ID_KEY);
        long startedAt = System.nanoTime();

        boolean completed = false;

        MDC.put(REQUEST_ID_KEY, requestId);

        try {
            response.setHeader(REQUEST_ID_HEADER, requestId);

            filterChain.doFilter(request, response);
            completed = true;
        } finally {
            try {
                long durationMs = TimeUnit.NANOSECONDS.toMillis(
                        System.nanoTime() - startedAt);

                int status = completed
                        ? response.getStatus()
                        : Math.max(
                                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                                response.getStatus());

                ACCESS_LOG.info(
                        "method={} path={} status={} durationMs={}",
                        safeMethod(request.getMethod()),
                        safePath(applicationPath(request)),
                        status,
                        durationMs);
            } finally {
                // Restore the previous context before the thread is reused.
                if (previousRequestId == null) {
                    MDC.remove(REQUEST_ID_KEY);
                } else {
                    MDC.put(REQUEST_ID_KEY, previousRequestId);
                }
            }
        }
    }

    private static String applicationPath(HttpServletRequest request) {
        return request.getRequestURI()
                .substring(request.getContextPath().length());
    }

    private static String safeMethod(String method) {
        return switch (method) {
            case "GET", "POST", "PUT", "PATCH", "DELETE",
                    "OPTIONS", "HEAD" -> method;
            default -> "OTHER";
        };
    }

    // Log only recognized API routes, never arbitrary user-supplied paths.
    private static String safePath(String path) {
        return switch (path) {
            case "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/logout",
                    "/api/auth/me",
                    "/api/companies",
                    "/api/admin/companies",
                    "/api/admin/students",
                    "/api/student/me",
                    "/api/student/profile" -> path;
            default -> normalizeResourcePath(path);
        };
    }

    private static String normalizeResourcePath(String path) {
        if (path.matches("/api/companies/[0-9]+")) {
            return "/api/companies/{driveId}";
        }

        if (path.matches("/api/companies/[0-9]+/finalized-applicants")) {
            return "/api/companies/{driveId}/finalized-applicants";
        }

        if (path.matches("/api/admin/students/[0-9]+")) {
            return "/api/admin/students/{studentId}";
        }

        if (path.matches("/api/admin/companies/[0-9]+")) {
            return "/api/admin/companies/{driveId}";
        }

        if (path.matches("/api/admin/companies/[0-9]+/applications")) {
            return "/api/admin/companies/{driveId}/applications";
        }

        if (path.matches(
                "/api/admin/companies/[0-9]+/applications/[0-9]+")) {
            return "/api/admin/companies/{driveId}/applications/{applicationId}";
        }

        if (path.matches("/api/admin/companies/[0-9]+/finalize")) {
            return "/api/admin/companies/{driveId}/finalize";
        }

        if (path.matches("/api/student/companies/[0-9]+/apply")) {
            return "/api/student/companies/{driveId}/apply";
        }

        return "/api/unknown";
    }
}
