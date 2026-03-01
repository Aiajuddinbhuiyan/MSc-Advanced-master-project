package com.boostphysioclinic.application;

import com.boostphysioclinic.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BookingSystemTest {

    private BookingSystem bookingSystem;
    private Patient patient;
    private Physiotherapist physio;

    @BeforeEach
    void setUp() {
        bookingSystem = new BookingSystem();

        patient = new Patient(
                "P1",
                "John Doe",
                "1 London Street",
                "07123456789"
        );

        physio = new Physiotherapist(
                "PH1",                 // id
                "Dr Smith",            // name  <-- IMPORTANT
                "1 London Street",     // address
                "07111111111",         // phone
                List.of("Massage", "Therapy")
        );

        bookingSystem.addPatient(patient);
        bookingSystem.addPhysiotherapist(physio);
    }

    // ✅ Successful booking
    @Test
    void shouldBookAppointmentSuccessfully() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertEquals(1, bookingSystem.getAppointments().size());
    }

    // ❌ Patient not found
    @Test
    void shouldNotBookIfPatientNotFound() {
        bookingSystem.bookAppointment("INVALID", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertTrue(bookingSystem.getAppointments().isEmpty());
    }

    // ❌ Physiotherapist not found
    @Test
    void shouldNotBookIfPhysioNotFound() {
        bookingSystem.bookAppointment("P1", "Unknown", "Massage", "2026-03-01 10:00");

        assertTrue(bookingSystem.getAppointments().isEmpty());
    }

    // ❌ Conflict booking
    @Test
    void shouldNotBookIfConflictExists() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertThrows(IllegalStateException.class, () -> {
            bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");
        });

        assertEquals(1, bookingSystem.getAppointments().size());
    }

    // ✅ Cancel appointment
    @Test
    void shouldCancelAppointment() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        String appointmentId = bookingSystem.getAppointments().get(0).getId();
        bookingSystem.cancelAppointment(appointmentId);

        assertEquals("cancelled", bookingSystem.getAppointments().get(0).getStatus());
    }

    // ❌ Cancel non-existing appointment (no crash)
    @Test
    void cancelNonExistingAppointmentShouldDoNothing() {
        bookingSystem.cancelAppointment("A999");

        assertTrue(true); // just ensure no exception
    }

    // ✅ Attend appointment
    @Test
    void shouldAttendAppointment() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        String appointmentId = bookingSystem.getAppointments().get(0).getId();
        bookingSystem.attendAppointment(appointmentId);

        assertEquals("attended", bookingSystem.getAppointments().get(0).getStatus());
    }

    // ❌ Attend non-existing appointment
    @Test
    void attendNonExistingAppointmentShouldDoNothing() {
        bookingSystem.attendAppointment("A999");

        assertTrue(true);
    }
    @Test
    void shouldThrowExceptionWhenPhysiotherapistIsNull() {
        Patient patient = new Patient("P1", "Alice", "Addr", "111");
        Treatment treatment = new Treatment("T1", "Back");

        assertThrows(IllegalArgumentException.class, () -> {
            new Appointment("A1", patient, null, treatment);
        });
    }
    @Test
    void shouldThrowExceptionWhenPatientIsNull() {
        Physiotherapist physio = new Physiotherapist("P1", "John", "Addr", "123", List.of("Back"));
        Treatment treatment = new Treatment("T1", "Back");

        assertThrows(IllegalArgumentException.class, () -> {
            new Appointment("A1", null, physio, treatment);
        });
    }
    @Test
    void shouldRejectDuplicateTimeSlotForSamePatient() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        assertThrows(IllegalStateException.class, () -> {
            bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");
        });
    }
    @Test
    void timetableShouldBeEmptyInitially() {
        Physiotherapist physio = new Physiotherapist("P1", "John", "Addr", "123", List.of("Back"));
        assertTrue(physio.getTimetable().isEmpty());
    }
    @Test
    void shouldRejectNullPatientId() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment(null, "Dr Smith", "Massage", "2026-03-01 10:00")
        );
    }

    @Test
    void shouldRejectNullPhysiotherapistName() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", null, "Massage", "2026-03-01 10:00")
        );
    }

    @Test
    void shouldRejectNullTreatmentName() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", "Dr Smith", null, "2026-03-01 10:00")
        );
    }

    @Test
    void shouldRejectNullDateTime() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", null)
        );
    }
    @Test
    void buildReportShouldContainPhysioNameAndSections() {
        bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", "2026-03-01 10:00");

        // Mark attended to influence the ranking section
        String appointmentId = bookingSystem.getAppointments().get(0).getId();
        bookingSystem.attendAppointment(appointmentId);

        String report = bookingSystem.buildReport();

        assertTrue(report.contains("=== Treatment Report ==="));
        assertTrue(report.contains("Physiotherapist: Dr Smith"));
        assertTrue(report.contains("=== Physiotherapists by Appointments Attended ==="));
        assertTrue(report.contains("Dr Smith"));
    }
    @Test
    void shouldRejectNullBookingParameters() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment(null, "Dr Smith", "Massage", "2026-03-01 10:00"));

        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", null, "Massage", "2026-03-01 10:00"));

        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", "Dr Smith", null, "2026-03-01 10:00"));

        assertThrows(IllegalArgumentException.class, () ->
                bookingSystem.bookAppointment("P1", "Dr Smith", "Massage", null));
    }
    @Test
    void addPatientShouldRejectNull() {
        assertThrows(IllegalArgumentException.class, () -> bookingSystem.addPatient(null));
    }

    @Test
    void addPhysiotherapistShouldRejectNull() {
        assertThrows(IllegalArgumentException.class, () -> bookingSystem.addPhysiotherapist(null));
    }
}