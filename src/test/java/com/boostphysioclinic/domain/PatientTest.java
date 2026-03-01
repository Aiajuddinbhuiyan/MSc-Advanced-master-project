package com.boostphysioclinic.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    @Test
    void patientStoresIdAndName() {
        Patient p = new Patient("P1", "John Doe", "Addr", "111");
        assertEquals("P1", p.getId());
        assertEquals("John Doe", p.getName());
    }

    @Test
    void toStringContainsIdAndName() {
        Patient p = new Patient("P1", "John Doe", "Addr", "111");
        String s = p.toString();
        assertTrue(s.contains("P1"));
        assertTrue(s.contains("John Doe"));
    }
}