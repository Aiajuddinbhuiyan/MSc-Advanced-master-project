package com.boostphysioclinic.application.audit;

import java.time.Instant;
import java.util.Map;

public record AuditEvent(
        Instant timestamp,
        AuditEventType type,
        Map<String, String> fields
) { }