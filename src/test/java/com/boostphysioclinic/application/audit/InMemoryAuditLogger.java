package com.boostphysioclinic.application.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class InMemoryAuditLogger implements AuditLogger {

    private final List<AuditEvent> events = new ArrayList<>();

    @Override
    public void record(AuditEvent event) {
        if (event != null) events.add(event);
    }

    public List<AuditEvent> events() {
        return Collections.unmodifiableList(events);
    }
}