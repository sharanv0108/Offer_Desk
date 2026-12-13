package com.offerdesk.offer_desk.logging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class AuditLogger {

    private static final Logger AUDIT = LoggerFactory.getLogger("offerdesk.audit");

    public void record(
            AuditEvent event,
            AuditOutcome outcome,
            Long actorId,
            AuditRole role,
            Long targetId,
            Long driveId,
            Long applicationId,
            Integer applicantCount,
            AuditReason reason) {
        write(
                outcome == AuditOutcome.FAILURE ? Level.WARN : Level.INFO,
                format(
                        event,
                        outcome,
                        actorId,
                        role,
                        targetId,
                        driveId,
                        applicationId,
                        applicantCount,
                        reason));
    }

    public void successAfterCommit(
            AuditEvent event,
            Long actorId,
            AuditRole role,
            Long targetId,
            Long driveId,
            Long applicationId,
            Integer applicantCount) {
        Runnable task =
                () ->
                        record(
                                event,
                                AuditOutcome.SUCCESS,
                                actorId,
                                role,
                                targetId,
                                driveId,
                                applicationId,
                                applicantCount,
                                null);

        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            String requestId = MDC.get("requestId");
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            String previous = MDC.get("requestId");
                            try {
                                if (requestId != null) {
                                    MDC.put("requestId", requestId);
                                }
                                task.run();
                            } finally {
                                if (previous == null) {
                                    MDC.remove("requestId");
                                } else {
                                    MDC.put("requestId", previous);
                                }
                            }
                        }
                    });
            return;
        }

        task.run();
    }

    static String format(
            AuditEvent event,
            AuditOutcome outcome,
            Long actorId,
            AuditRole role,
            Long targetId,
            Long driveId,
            Long applicationId,
            Integer applicantCount,
            AuditReason reason) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("event", event.name());
        if (actorId != null) {
            fields.put("actorId", Long.toString(actorId));
        }
        if (role != null) {
            fields.put("role", role.name());
        }
        if (targetId != null) {
            fields.put("targetId", Long.toString(targetId));
        }
        if (driveId != null) {
            fields.put("driveId", Long.toString(driveId));
        }
        if (applicationId != null) {
            fields.put("applicationId", Long.toString(applicationId));
        }
        if (applicantCount != null) {
            fields.put("applicantCount", Integer.toString(applicantCount));
        }
        fields.put("outcome", outcome.name());
        if (reason != null) {
            fields.put("reason", reason.name());
        }

        StringJoiner joiner = new StringJoiner(" ");
        fields.forEach((key, value) -> joiner.add(key + "=" + value));
        return joiner.toString();
    }

    private void write(Level level, String message) {
        try {
            if (level == Level.WARN) {
                AUDIT.warn(message);
            } else {
                AUDIT.info(message);
            }
        } catch (RuntimeException ignored) {
            // Audit failures must not affect business outcomes.
        }
    }
}
