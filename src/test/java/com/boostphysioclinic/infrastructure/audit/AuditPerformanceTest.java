package com.boostphysioclinic.infrastructure.audit;

import com.boostphysioclinic.application.BookingSystem;
import com.boostphysioclinic.application.audit.AuditLogger;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AuditPerformanceTest {

    @TempDir
    Path tempDir;

    /**
     * This is a MANUAL benchmark for H2 evidence.
     * To run it, temporarily comment out/remove @Disabled, run in IntelliJ, take a screenshot of output,
     * then add @Disabled back so Maven CI stays clean.
     */
    @Test
   // @Disabled("Manual benchmark for H2 evidence - remove @Disabled to run")
    void measureAuditOverheadAndStorage() throws Exception {

        int warmup = 200;
        int n = 2000;

        // 1) Baseline system (noop logger)
        BookingSystem baseline = createSystem(AuditLogger.noop());
        warmupBookings(baseline, warmup);

        long baselineBookNanos = timeBookings(baseline, n);
        long baselineCancelNanos = timeCancels(baseline);
        long baselineAttendNanos = timeAttends(baseline);

        // 2) Audited system (file logger)
        Path logFile = tempDir.resolve("audit.log");
        long auditedBookNanos;
        long auditedCancelNanos;
        long auditedAttendNanos;

        try (FileAuditLogger fileLogger = new FileAuditLogger(logFile, true)) {
            BookingSystem audited = createSystem(fileLogger);
            warmupBookings(audited, warmup);

            auditedBookNanos = timeBookings(audited, n);
            auditedCancelNanos = timeCancels(audited);
            auditedAttendNanos = timeAttends(audited);
        }

        // Verify tamper-evidence still holds
        assertTrue(AuditLogVerifier.verify(logFile));

        long bytes = Files.size(logFile);
        long lines = Files.readAllLines(logFile).size();
        double bytesPerEvent = (lines == 0) ? 0 : (double) bytes / lines;

        // Print results (take screenshot of this output)
        System.out.println("\n=== H2 Audit Overhead Benchmark (Manual) ===");
        printOp("BOOK", baselineBookNanos, auditedBookNanos, n);
        printOp("CANCEL", baselineCancelNanos, auditedCancelNanos, n);
        printOp("ATTEND", baselineAttendNanos, auditedAttendNanos, n);

        System.out.println("\n=== Storage ===");
        System.out.println("Audit log lines (events): " + lines);
        System.out.println("Audit log size (bytes):   " + bytes);
        System.out.printf("Approx bytes/event:       %.2f%n", bytesPerEvent);
    }

    private BookingSystem createSystem(AuditLogger logger) {
        BookingSystem system = new BookingSystem(logger);
        system.addPatient(new Patient("P1", "John Doe", "Addr", "111"));
        system.addPhysiotherapist(new Physiotherapist("PH1", "Dr Smith", "Addr", "222", List.of("Massage")));
        return system;
    }

    private void warmupBookings(BookingSystem system, int warmup) {
        for (int i = 0; i < warmup; i++) {
            system.bookAppointment("P1", "Dr Smith", "Massage", "WARMUP-" + i);
        }
        // clear: we keep it simple; warmup just stabilises JIT
    }

    private long timeBookings(BookingSystem system, int n) {
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            system.bookAppointment("P1", "Dr Smith", "Massage", "DT-" + i); // unique, no conflicts
        }
        return System.nanoTime() - start;
    }

    private long timeCancels(BookingSystem system) {
        // cancel all appointments
        long start = System.nanoTime();
        system.getAppointments().forEach(a -> system.cancelAppointment(a.getId()));
        return System.nanoTime() - start;
    }

    private long timeAttends(BookingSystem system) {
        // attend all appointments
        long start = System.nanoTime();
        system.getAppointments().forEach(a -> system.attendAppointment(a.getId()));
        return System.nanoTime() - start;
    }

    private void printOp(String name, long baseNanos, long auditedNanos, int nOps) {
        double baseMs = baseNanos / 1_000_000.0;
        double audMs = auditedNanos / 1_000_000.0;

        double basePerOp = baseMs / nOps;
        double audPerOp = audMs / nOps;

        double overheadPct = (baseNanos == 0) ? 0 : ((auditedNanos - baseNanos) * 100.0 / baseNanos);

        System.out.printf("%s: baseline %.4f ms/op, audited %.4f ms/op, overhead %.2f%%%n",
                name, basePerOp, audPerOp, overheadPct);
    }
}