package com.boostphysioclinic.infrastructure.persistence;

import com.boostphysioclinic.application.BookingSystem;
import com.boostphysioclinic.application.audit.AuditLogger;
import com.boostphysioclinic.application.persistence.PatientRepository;
import com.boostphysioclinic.domain.Patient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PatientPersistenceTest {

    @Test
    void patientShouldPersistAcrossNewBookingSystemInstance() {
        String url = "jdbc:h2:mem:clinic;DB_CLOSE_DELAY=-1;MODE=PostgreSQL";
        String user = "sa";
        String pass = "";

        FlywayMigrations.migrate(url, user, pass);
        PatientRepository repo = new JdbcPatientRepository(url, user, pass);

        BookingSystem s1 = new BookingSystem(AuditLogger.noop(), repo);
        s1.addPatient(new Patient("PX1", "Persisted", "Addr", "123"));

        BookingSystem s2 = new BookingSystem(AuditLogger.noop(), repo);
        assertTrue(s2.getPatients().stream().anyMatch(p -> p.getId().equals("PX1")));
    }
}