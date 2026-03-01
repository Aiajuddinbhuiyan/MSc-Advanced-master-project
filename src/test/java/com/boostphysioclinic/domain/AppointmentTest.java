package com.boostphysioclinic.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    @Test
    void constructorStoresFieldsAndDefaultStatusIsBooked() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        Appointment appointment = new Appointment("A1", patient, physio, treatment);

        assertEquals("A1", appointment.getId());
        assertEquals(patient, appointment.getPatient());
        assertEquals(treatment, appointment.getTreatment());

        // These are the “immutable” physio details stored in Appointment
        assertEquals("PH1", appointment.getPhysiotherapistId());
        assertEquals("Dr Smith", appointment.getPhysiotherapistName());

        assertEquals("booked", appointment.getStatus());
    }

    @Test
    void attendChangesStatusToAttended() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        Appointment appointment = new Appointment("A1", patient, physio, treatment);

        appointment.attend();

        assertEquals("attended", appointment.getStatus());
    }

    @Test
    void cancelChangesStatusToCancelled() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        Appointment appointment = new Appointment("A1", patient, physio, treatment);

        appointment.cancel();

        assertEquals("cancelled", appointment.getStatus());
    }

    @Test
    void constructorRejectsNullId() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        assertThrows(IllegalArgumentException.class, () ->
                new Appointment(null, patient, physio, treatment)
        );
    }

    @Test
    void constructorRejectsNullPatient() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        assertThrows(IllegalArgumentException.class, () ->
                new Appointment("A1", null, physio, treatment)
        );
    }

    @Test
    void constructorRejectsNullPhysiotherapist() {
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");
        Treatment treatment = new Treatment("Massage", "2026-03-01 10:00");

        assertThrows(IllegalArgumentException.class, () ->
                new Appointment("A1", patient, null, treatment)
        );
    }

    @Test
    void constructorRejectsNullTreatment() {
        Physiotherapist physio = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John Doe", "Addr", "222");

        assertThrows(IllegalArgumentException.class, () ->
                new Appointment("A1", patient, physio, null)
        );
    }
}