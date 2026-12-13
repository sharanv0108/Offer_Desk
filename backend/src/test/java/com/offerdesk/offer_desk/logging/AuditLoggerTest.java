package com.offerdesk.offer_desk.logging;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
class AuditLoggerTest {

    @Autowired private AuditLogger auditLogger;
    @Autowired private PlatformTransactionManager transactionManager;

    private final Logger logger = (Logger) LoggerFactory.getLogger("offerdesk.audit");
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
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
        MDC.remove("requestId");
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
        MDC.remove("requestId");
    }

    @Test
    void formatsStructuredKeyValueMessagesWithoutSensitivePayloads() {
        String message =
                AuditLogger.format(
                        AuditEvent.DRIVE_FINALIZED,
                        AuditOutcome.SUCCESS,
                        1L,
                        AuditRole.ADMIN,
                        null,
                        13L,
                        null,
                        7,
                        null);

        assertThat(message)
                .isEqualTo(
                        "event=DRIVE_FINALIZED actorId=1 role=ADMIN driveId=13 applicantCount=7"
                                + " outcome=SUCCESS");
        assertThat(message).doesNotContain("password");
        assertThat(message).doesNotContain("Bearer");
        assertThat(message).doesNotContain("@");
    }

    @Test
    void failureEventsUseWarnLevelAndReasonCodes() {
        auditLogger.record(
                AuditEvent.LOGIN,
                AuditOutcome.FAILURE,
                null,
                null,
                null,
                null,
                null,
                null,
                AuditReason.INVALID_CREDENTIALS);

        assertThat(appender.list).hasSize(1);
        ILoggingEvent event = appender.list.get(0);
        assertThat(event.getLevel()).isEqualTo(Level.WARN);
        assertThat(event.getFormattedMessage())
                .isEqualTo("event=LOGIN outcome=FAILURE reason=INVALID_CREDENTIALS");
    }

    @Test
    void successIsLoggedOnlyAfterCommit() {
        MDC.put("requestId", "commit-request");
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.executeWithoutResult(
                status -> {
                    auditLogger.successAfterCommit(
                            AuditEvent.DRIVE_CREATED,
                            1L,
                            AuditRole.ADMIN,
                            null,
                            42L,
                            null,
                            null);
                    assertThat(appender.list).isEmpty();
                });

        assertThat(appender.list).hasSize(1);
        ILoggingEvent event = appender.list.get(0);
        assertThat(event.getLevel()).isEqualTo(Level.INFO);
        assertThat(event.getFormattedMessage())
                .isEqualTo("event=DRIVE_CREATED actorId=1 role=ADMIN driveId=42 outcome=SUCCESS");
        assertThat(event.getMDCPropertyMap().get("requestId")).isEqualTo("commit-request");
    }

    @Test
    void rollbackDoesNotProduceSuccessEvent() {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.executeWithoutResult(
                status -> {
                    auditLogger.successAfterCommit(
                            AuditEvent.APPLICATION_SUBMITTED,
                            9L,
                            AuditRole.STUDENT,
                            null,
                            13L,
                            105L,
                            null);
                    status.setRollbackOnly();
                });

        assertThat(appender.list).isEmpty();
    }
}
