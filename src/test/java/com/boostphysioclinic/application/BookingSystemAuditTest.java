package com.boostphysioclinic.application;

import com.boostphysioclinic.application.audit.*;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingSystemAuditTest {

    private BookingSystem system;
    private InMemoryAuditLogger audit;

    @BeforeEach
    void setup() {
        audit = new InMemoryAuditLogger();
        system = new BookingSystem(audit);

        system.addPatient(new Patient("P1", "John Doe", "Addr", "111"));
        system.addPhysiotherapist(new Physiotherapist("PH1", "Dr Smith", "Addr", "222", List.of("Massage")));
    }

    @Test
    void bookingShouldEmitBookedEvent() {
        system.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");
        assertTrue(audit.events().stream().anyMatch(e -> e.type() == AuditEventType.APPOINTMENT_BOOKED));
    }

    @Test
    void conflictShouldEmitRejectedConflictEvent() {
        system.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertThrows(IllegalStateException.class, () ->
                system.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00")
        );
        assertTrue(audit.events().stream().anyMatch(e -> e.type() == AuditEventType.BOOKING_REJECTED_CONFLICT));
    }

    @Test
    void cancelShouldEmitCancelledEventWhenAppointmentExists() {
        system.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");
        String id = system.getAppointments().get(0).getId();

        system.cancelAppointment(id);
        assertTrue(audit.events().stream().anyMatch(e -> e.type() == AuditEventType.APPOINTMENT_CANCELLED));
    }
    @Test
    void patientNotFoundShouldEmitRejectedPatientNotFoundEvent() {
        system.bookAppointment("P404", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertTrue(audit.events().stream()
                .anyMatch(e -> e.type() == AuditEventType.BOOKING_REJECTED_PATIENT_NOT_FOUND));
    }

    @Test
    void physioNotFoundShouldEmitRejectedPhysioNotFoundEvent() {
        system.bookAppointment("P1", "Unknown Physio", "Massage", "2026-03-01 10:00");

        assertTrue(audit.events().stream()
                .anyMatch(e -> e.type() == AuditEventType.BOOKING_REJECTED_PHYSIO_NOT_FOUND));
    }
    @Test
    void addingPhysioShouldEmitPhysioAddedEvent() {
        // setup() already adds a physio, so we just check the events list
        assertTrue(audit.events().stream()
                .anyMatch(e -> e.type() == AuditEventType.PHYSIOTHERAPIST_ADDED));
    }
}