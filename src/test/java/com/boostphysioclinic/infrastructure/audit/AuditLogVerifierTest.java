package com.boostphysioclinic.infrastructure.audit;

import com.boostphysioclinic.application.audit.AuditEvent;
import com.boostphysioclinic.application.audit.AuditEventType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AuditLogVerifierTest {

    @TempDir
    Path tempDir;

    @Test
    void verifierShouldPassThenFailIfTampered() throws Exception {
        Path logFile = tempDir.resolve("audit.log");

        try (FileAuditLogger logger = new FileAuditLogger(logFile)) {
            logger.record(new AuditEvent(Instant.now(), AuditEventType.PATIENT_ADDED, Map.of("patientId", "P1")));
            logger.record(new AuditEvent(Instant.now(), AuditEventType.APPOINTMENT_BOOKED, Map.of("appointmentId", "A1")));
            logger.record(new AuditEvent(Instant.now(), AuditEventType.APPOINTMENT_CANCELLED, Map.of("appointmentId", "A1")));
        }

        assertTrue(AuditLogVerifier.verify(logFile));

        // Tamper: change one character in line 2
        List<String> lines = Files.readAllLines(logFile);
        String tampered = lines.get(1).replace("APPOINTMENT_BOOKED", "APPOINTMENT_BOOKED_X");
        lines.set(1, tampered);
        Files.write(logFile, lines);

        assertFalse(AuditLogVerifier.verify(logFile));
    }
}