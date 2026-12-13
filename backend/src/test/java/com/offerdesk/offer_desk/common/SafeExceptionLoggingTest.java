package com.offerdesk.offer_desk.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.offerdesk.offer_desk.logging.AuditActorResolver;
import com.offerdesk.offer_desk.logging.AuditLogger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ProblemDetail;

class SafeExceptionLoggingTest {

    private final Logger logger =
            (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private ListAppender<ILoggingEvent> appender;
    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler(new AuditLogger(), mock(AuditActorResolver.class));
        appender =
                new ListAppender<>() {
                    @Override
                    protected void append(ILoggingEvent event) {
                        event.prepareForDeferredProcessing();
                        super.append(event);
                    }
                };
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
    }

    @Test
    void unexpectedAndIntegrityLogsOmitExceptionMessagesAndCauses() {
        ResponseEntity<ProblemDetail> unexpected =
                handler.handleUnexpected(
                        new RuntimeException("password=SuperSecret password hash leak"));
        assertThat(unexpected.getBody().getDetail()).doesNotContain("SuperSecret");

        handler.handleDataIntegrity(
                new DataIntegrityViolationException(
                        "Duplicate entry 'audit.student@college.edu' for key 'email'"));

        String joined =
                String.join(
                        "\n",
                        appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList());
        assertThat(joined).contains("category=UNEXPECTED_ERROR");
        assertThat(joined).contains("category=DATA_INTEGRITY_VIOLATION");
        assertThat(joined).doesNotContain("SuperSecret");
        assertThat(joined).doesNotContain("audit.student@college.edu");
        assertThat(joined).doesNotContain("password=");
    }
}
