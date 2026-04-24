package com.boostphysioclinic.application.persistence;

import com.boostphysioclinic.domain.Patient;

import java.util.List;

public interface PatientRepository {
    void save(Patient patient);
    void deleteById(String patientId);
    List<Patient> findAll();

    static PatientRepository noop() {
        return new PatientRepository() {
            @Override public void save(Patient patient) { }
            @Override public void deleteById(String patientId) { }
            @Override public List<Patient> findAll() { return List.of(); }
        };
    }
}