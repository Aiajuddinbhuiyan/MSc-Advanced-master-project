package com.boostphysioclinic.application.audit;

public interface AuditLogger {
    void record(AuditEvent event);

    static AuditLogger noop() {
        return event -> { };
    }
}