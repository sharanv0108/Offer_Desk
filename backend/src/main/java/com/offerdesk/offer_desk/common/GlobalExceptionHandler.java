package com.offerdesk.offer_desk.common;

import com.offerdesk.offer_desk.common.exception.BadRequestException;
import com.offerdesk.offer_desk.common.exception.ConflictException;
import com.offerdesk.offer_desk.common.exception.IneligibleException;
import com.offerdesk.offer_desk.common.exception.NotFoundException;
import com.offerdesk.offer_desk.common.exception.UnauthorizedException;
import com.offerdesk.offer_desk.logging.AuditActorResolver;
import com.offerdesk.offer_desk.logging.AuditEvent;
import com.offerdesk.offer_desk.logging.AuditLogger;
import com.offerdesk.offer_desk.logging.AuditOutcome;
import com.offerdesk.offer_desk.logging.AuditReason;
import com.offerdesk.offer_desk.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final AuditLogger auditLogger;
    private final AuditActorResolver auditActorResolver;

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleStatus(ResponseStatusException exception) {
        String detail =
                exception.getReason() == null
                        ? exception.getStatusCode().toString()
                        : exception.getReason();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(exception.getStatusCode(), detail);
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        problem.setTitle(status == null ? "Request Failed" : status.getReasonPhrase());
        return ResponseEntity.status(exception.getStatusCode()).body(problem);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(BadRequestException exception) {
        return problem(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> handleConflict(ConflictException exception) {
        return problem(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(IneligibleException.class)
    public ResponseEntity<ProblemDetail> handleIneligible(IneligibleException exception) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetail> handleUnauthorized(UnauthorizedException exception) {
        return problem(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException exception) {
        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        problem.setTitle("Bad Request");
        Map<String, String> errors = new LinkedHashMap<>();
        exception
                .getBindingResult()
                .getFieldErrors()
                .forEach(
                        error ->
                                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleMalformedBody(
            HttpMessageNotReadableException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Request body is missing or malformed");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NoResourceFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found");
    }

    // Wrong username or password at login — AuthService already records LOGIN FAILURE.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(BadCredentialsException exception) {
        return problem(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }

    // Missing, expired or invalid token on a protected endpoint
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(
            AuthenticationException exception, HttpServletRequest request) {
        if (request.getAttribute(JwtAuthenticationFilter.JWT_REJECTED_ATTR) == null) {
            auditLogger.record(
                    AuditEvent.AUTHENTICATION_REQUIRED,
                    AuditOutcome.FAILURE,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    AuditReason.MISSING_AUTHENTICATION);
        }
        return problem(HttpStatus.UNAUTHORIZED, "Authentication is required");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException exception) {
        AuditActorResolver.Actor actor = auditActorResolver.current().orElse(null);
        auditLogger.record(
                AuditEvent.ACCESS_DENIED,
                AuditOutcome.FAILURE,
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role(),
                null,
                null,
                null,
                null,
                AuditReason.INSUFFICIENT_PERMISSIONS);
        return problem(HttpStatus.FORBIDDEN, "You do not have permission to access this resource");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException exception) {
        return problem(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type is not supported");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "Request method is not supported");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(
            DataIntegrityViolationException exception) {
        logSafeDiagnostic(AuditReason.DATA_INTEGRITY_VIOLATION, exception, false);
        return problem(
                HttpStatus.CONFLICT,
                "The request conflicts with existing data. Check unique fields and try again.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exception) {
        logSafeDiagnostic(AuditReason.UNEXPECTED_ERROR, exception, true);
        return problem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.");
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        return ResponseEntity.status(status).body(problem);
    }

    private void logSafeDiagnostic(AuditReason category, Throwable exception, boolean error) {
        String origin = safeOrigin(exception);
        if (error) {
            log.error(
                    "category={} exceptionClass={} origin={}",
                    category.name(),
                    exception.getClass().getName(),
                    origin);
        } else {
            log.warn(
                    "category={} exceptionClass={} origin={}",
                    category.name(),
                    exception.getClass().getName(),
                    origin);
        }
    }

    private static String safeOrigin(Throwable exception) {
        StackTraceElement[] stack = exception.getStackTrace();
        if (stack == null) {
            return "unknown";
        }
        for (StackTraceElement frame : stack) {
            if (frame.getClassName().startsWith("com.offerdesk.offer_desk")) {
                return frame.getClassName() + "#" + frame.getMethodName();
            }
        }
        return stack.length == 0 ? "unknown" : stack[0].getClassName() + "#" + stack[0].getMethodName();
    }
}
