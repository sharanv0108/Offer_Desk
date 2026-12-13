package com.offerdesk.offer_desk.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.offerdesk.offer_desk.logging.AuditActorResolver;
import com.offerdesk.offer_desk.logging.AuditLogger;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler(new AuditLogger(), mock(AuditActorResolver.class));

    @Test
    void statusExceptionsKeepTheirHttpStatusAndReason() {
        ResponseEntity<ProblemDetail> response =
                handler.handleStatus(
                        new ResponseStatusException(HttpStatus.CONFLICT, "Already finalized"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getDetail()).isEqualTo("Already finalized");
    }

    @Test
    void unreadableBodyBecomesBadRequestProblem() {
        ResponseEntity<ProblemDetail> response =
                handler.handleMalformedBody(mock(HttpMessageNotReadableException.class));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getDetail())
                .isEqualTo("Request body is missing or malformed");
    }

    @Test
    void validationErrorsAreDeduplicatedPerField() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "loginRequest");
        bindingResult.addError(new FieldError("loginRequest", "username", "first message"));
        bindingResult.addError(new FieldError("loginRequest", "username", "second message"));
        bindingResult.addError(new FieldError("loginRequest", "password", "Password is required"));

        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        ResponseEntity<ProblemDetail> response = handler.handleValidation(exception);

        @SuppressWarnings("unchecked")
        Map<String, String> errors =
                (Map<String, String>) response.getBody().getProperties().get("errors");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(errors).containsOnlyKeys("username", "password");
        assertThat(errors.get("username")).isEqualTo("first message");
    }

    @Test
    void unexpectedExceptionReturnsSanitizedInternalError() {
        ResponseEntity<ProblemDetail> response =
                handler.handleUnexpected(new RuntimeException("sensitive detail"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getDetail()).doesNotContain("sensitive detail");
    }
}
