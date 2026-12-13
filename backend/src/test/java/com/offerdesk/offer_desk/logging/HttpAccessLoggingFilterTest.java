package com.offerdesk.offer_desk.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.ServletException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class HttpAccessLoggingFilterTest {

    private final HttpAccessLoggingFilter filter =
            new HttpAccessLoggingFilter();

    private final Logger logger =
            (Logger) LoggerFactory.getLogger("offerdesk.access");

    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        appender = new ListAppender<>() {
            @Override
            protected void append(ILoggingEvent event) {
                event.prepareForDeferredProcessing();
                super.append(event);
            }
        };

        appender.start();
        logger.addAppender(appender);
        MDC.remove("requestId");
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
        MDC.remove("requestId");
    }

    @Test
    void successfulRequestIsLoggedWithRequestId() throws Exception {
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/companies");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
            assertNotNull(MDC.get("requestId"));
            assertEquals(
                    response.getHeader("X-Request-ID"),
                    MDC.get("requestId"));
            response.setStatus(200);
        });

        String requestId = response.getHeader("X-Request-ID");

        assertNotNull(requestId);
        assertEquals(requestId, UUID.fromString(requestId).toString());
        assertEquals(1, appender.list.size());

        ILoggingEvent event = appender.list.get(0);

        assertTrue(event.getFormattedMessage()
                .contains("method=GET path=/api/companies status=200"));

        assertEquals(
                requestId,
                event.getMDCPropertyMap().get("requestId"));

        assertNull(MDC.get("requestId"));
    }

    @Test
    void unauthorizedAndForbiddenRequestsAreLogged() throws Exception {
        for (int status : new int[] {401, 403}) {
            MockHttpServletRequest request =
                    new MockHttpServletRequest(
                            "GET", "/api/admin/students");

            MockHttpServletResponse response =
                    new MockHttpServletResponse();

            filter.doFilter(
                    request,
                    response,
                    (req, res) -> response.setStatus(status));

            assertEquals(status, response.getStatus());
            assertNotNull(response.getHeader("X-Request-ID"));
        }

        assertEquals(2, appender.list.size());

        assertTrue(appender.list.get(0)
                .getFormattedMessage().contains("status=401"));

        assertTrue(appender.list.get(1)
                .getFormattedMessage().contains("status=403"));

        assertNull(MDC.get("requestId"));
    }

    @Test
    void sensitiveRequestInformationIsExcluded() throws Exception {
        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "POST", "/api/student/companies/123/apply");

        request.setQueryString("password=secret-password");
        request.addHeader("Authorization", "Bearer secret-token");
        request.addHeader("X-Request-ID", "untrusted-request-id");
        request.setContent("secret-request-body".getBytes(
                java.nio.charset.StandardCharsets.UTF_8));

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        filter.doFilter(
                request,
                response,
                (req, res) -> response.setStatus(201));

        String message = appender.list.get(0).getFormattedMessage();

        assertTrue(message.contains(
                "path=/api/student/companies/{driveId}/apply"));

        assertFalse(message.contains("secret-password"));
        assertFalse(message.contains("secret-token"));
        assertFalse(message.contains("secret-request-body"));
        assertFalse(message.contains("/123/"));

        assertFalse("untrusted-request-id".equals(
                response.getHeader("X-Request-ID")));

        MockHttpServletRequest unknownRequest =
                new MockHttpServletRequest(
                        "GET", "/api/unknown-sensitive-value");

        MockHttpServletResponse unknownResponse =
                new MockHttpServletResponse();

        filter.doFilter(
                unknownRequest,
                unknownResponse,
                (req, res) -> unknownResponse.setStatus(404));

        String unknownMessage =
                appender.list.get(1).getFormattedMessage();

        assertTrue(unknownMessage.contains("path=/api/unknown"));
        assertFalse(unknownMessage.contains("unknown-sensitive-value"));
    }

    @Test
    void failureIsLoggedAndPreviousContextIsRestored() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/companies");

        MockHttpServletResponse response =
                new MockHttpServletResponse();

        MDC.put("requestId", "previous-request");

        assertThrows(
                ServletException.class,
                () -> filter.doFilter(request, response, (req, res) -> {
                    throw new ServletException("internal-sensitive-detail");
                }));

        assertEquals(1, appender.list.size());

        String message = appender.list.get(0).getFormattedMessage();

        assertTrue(message.contains("status=500"));
        assertFalse(message.contains("internal-sensitive-detail"));
        assertEquals("previous-request", MDC.get("requestId"));
    }
}
