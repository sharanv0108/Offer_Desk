package com.offerdesk.offer_desk.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.auth.exception.InvalidCredentialsException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void invalidCredentialsBecomeUnauthorizedProblem() {
        ProblemDetail problem = handler.handleInvalidCredentials(new InvalidCredentialsException());

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(problem.getTitle()).isEqualTo("Unauthorized");
        assertThat(problem.getDetail()).isEqualTo("Invalid email or password");
    }

    @Test
    void unreadableBodyBecomesBadRequestProblem() {
        ProblemDetail problem =
                handler.handleUnreadableBody(mock(HttpMessageNotReadableException.class));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Bad Request");
        assertThat(problem.getDetail()).isEqualTo("Request body is missing or malformed");
    }

    @Test
    void accessDeniedBecomesForbiddenProblem() {
        ProblemDetail problem = handler.handleAccessDenied(new AccessDeniedException("denied"));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(problem.getTitle()).isEqualTo("Forbidden");
    }

    @Test
    void unsupportedMediaTypeBecomesUnsupportedMediaTypeProblem() {
        ProblemDetail problem =
                handler.handleUnsupportedMediaType(mock(HttpMediaTypeNotSupportedException.class));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value());
        assertThat(problem.getTitle()).isEqualTo("Unsupported Media Type");
    }

    @Test
    void unsupportedMethodBecomesMethodNotAllowedProblem() {
        ProblemDetail problem =
                handler.handleMethodNotSupported(mock(HttpRequestMethodNotSupportedException.class));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED.value());
        assertThat(problem.getTitle()).isEqualTo("Method Not Allowed");
    }

    @Test
    void validationErrorsAreDeduplicatedPerField() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "loginRequest");
        bindingResult.addError(new FieldError("loginRequest", "email", "first message"));
        bindingResult.addError(new FieldError("loginRequest", "email", "second message"));
        bindingResult.addError(new FieldError("loginRequest", "password", "Password is required"));

        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);

        ProblemDetail problem = handler.handleValidation(exception);

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Bad Request");

        @SuppressWarnings("unchecked")
        Map<String, String> errors = (Map<String, String>) problem.getProperties().get("errors");

        assertThat(errors).containsOnlyKeys("email", "password");
        assertThat(errors.get("email")).isEqualTo("first message");
    }

    @Test
    void unexpectedExceptionBecomesSanitizedInternalError() {
        ProblemDetail problem = handler.handleUnexpected(new RuntimeException("sensitive detail"));

        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getTitle()).isEqualTo("Internal Server Error");
        assertThat(problem.getDetail()).doesNotContain("sensitive detail");
    }
}
