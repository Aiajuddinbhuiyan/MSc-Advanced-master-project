package com.boostphysioclinic.domain;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PhysiotherapistTest {

    @Test
    void timetableStartsEmpty() {
        Physiotherapist p = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        assertTrue(p.getTimetable().isEmpty());
    }

    @Test
    void addAppointmentAddsToTimetable() {
        Physiotherapist p = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        Patient patient = new Patient("P1", "John", "Addr", "222");
        Treatment t = new Treatment("Massage", "2026-03-01 10:00");
        Appointment a = new Appointment("A1", patient, p, t);

        p.addAppointment(a);

        assertEquals(1, p.getTimetable().size());
    }

    @Test
    void addAppointmentRejectsNull() {
        Physiotherapist p = new Physiotherapist("PH1", "Dr Smith", "Addr", "111", List.of("Massage"));
        assertThrows(NullPointerException.class, () -> p.addAppointment(null));
    }
}