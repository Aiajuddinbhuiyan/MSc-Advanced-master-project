package com.boostphysioclinic.application;

import com.boostphysioclinic.domain.Appointment;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingSystemTest {

    private BookingSystem bookingSystem;

    @BeforeEach
    void setUp() {
        bookingSystem = new BookingSystem();

        // Add sample data
        bookingSystem.addPatient(new Patient("P1", "John Doe", "123 Main St", "555-1234"));
        bookingSystem.addPatient(new Patient("P2", "Jane Smith", "456 Elm St", "555-5678"));
        bookingSystem.addPhysiotherapist(new Physiotherapist("T1", "Helen Smith", "789 Oak St", "555-9101", List.of("Rehabilitation", "Physiotherapy")));
        bookingSystem.addPhysiotherapist(new Physiotherapist("T2", "Mike Johnson", "123 Maple St", "555-1122", List.of("Osteopathy", "Massage")));
    }

    @Test
    void testAddPatient() {
        Patient newPatient = new Patient("P3", "Alice Brown", "321 Pine St", "555-3344");
        bookingSystem.addPatient(newPatient);

        // Verify the patient was added
        assertEquals("Alice Brown", bookingSystem.findPatientById("P3").getName());
    }

    @Test
    void testRemovePatient() {
        bookingSystem.removePatient("P1");
        assertNull(bookingSystem.findPatientById("P1"));
    }

    @Test
    void testBookAppointment() {
        bookingSystem.bookAppointment("P1", "Helen Smith", "Massage", "2025-05-01 10:00");
        assertEquals(1, bookingSystem.getAppointments().size());
        assertEquals("booked", bookingSystem.getAppointments().get(0).getStatus());
    }

    @Test
    void testCancelAppointment() {
        bookingSystem.bookAppointment("P1", "Helen Smith", "Massage", "2025-05-01 10:00");
        Appointment appointment = bookingSystem.getAppointments().get(0);
        bookingSystem.cancelAppointment(appointment.getId());

        assertEquals("cancelled", appointment.getStatus());
    }

    @Test
    void testAttendAppointment() {
        bookingSystem.bookAppointment("P1", "Helen Smith", "Massage", "2025-05-01 10:00");
        Appointment appointment = bookingSystem.getAppointments().get(0);
        bookingSystem.attendAppointment(appointment.getId());

        assertEquals("attended", appointment.getStatus());
    }

    @Test
    void testPrintReport() {
        bookingSystem.bookAppointment("P1", "Helen Smith", "Massage", "2025-05-01 10:00");
        bookingSystem.bookAppointment("P2", "Mike Johnson", "Osteopathy", "2025-05-02 14:00");

        // Simulating attendance
        bookingSystem.getAppointments().get(0).attend();
        bookingSystem.getAppointments().get(1).attend();

        bookingSystem.printReport();

        assertEquals(2, bookingSystem.getAppointments().size());
    }
}