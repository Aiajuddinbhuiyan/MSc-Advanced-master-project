package com.boostphysioclinic.application;

import com.boostphysioclinic.application.audit.AuditEvent;
import com.boostphysioclinic.application.audit.AuditEventType;
import com.boostphysioclinic.application.audit.AuditLogger;
import com.boostphysioclinic.application.persistence.PatientRepository;
import com.boostphysioclinic.domain.Appointment;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import com.boostphysioclinic.domain.Treatment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BookingSystem {

    private final AuditLogger auditLogger;
    private final PatientRepository patientRepository;

    private final List<Patient> patients;
    private final List<Physiotherapist> physiotherapists;
    private final List<Appointment> appointments;
    private int appointmentCounter;

    public BookingSystem() {
        this(AuditLogger.noop(), PatientRepository.noop());
    }

    public BookingSystem(AuditLogger auditLogger) {
        this(auditLogger, PatientRepository.noop());
    }

    public BookingSystem(AuditLogger auditLogger, PatientRepository patientRepository) {
        this.patients = new ArrayList<>();
        this.physiotherapists = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.appointmentCounter = 1;

        this.auditLogger = (auditLogger == null) ? AuditLogger.noop() : auditLogger;
        this.patientRepository = (patientRepository == null) ? PatientRepository.noop() : patientRepository;

        this.patients.addAll(this.patientRepository.findAll());
    }

    // ----------------------------
    // Patient Methods
    // ----------------------------

    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("patient cannot be null");
        }

        patients.removeIf(p -> p.getId().equals(patient.getId()));
        patients.add(patient);

        patientRepository.save(patient);

        auditLogger.record(new AuditEvent(
                Instant.now(),
                AuditEventType.PATIENT_ADDED,
                Map.of("patientId", patient.getId(), "patientName", patient.getName())
        ));
    }

    public void removePatient(String patientId) {
        boolean removed = patients.removeIf(p -> p.getId().equals(patientId));

        if (removed) {
            patientRepository.deleteById(patientId);
        }

        auditLogger.record(new AuditEvent(
                Instant.now(),
                AuditEventType.PATIENT_REMOVED,
                Map.of("patientId", patientId, "removed", String.valueOf(removed))
        ));
    }

    public List<Patient> getPatients() {
        return Collections.unmodifiableList(patients);
    }

    public void listPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients available.");
        } else {
            patients.forEach(System.out::println);
        }
    }

    private Patient findPatientById(String id) {
        return patients.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // ----------------------------
    // Physiotherapist Methods
    // ----------------------------

    public void addPhysiotherapist(Physiotherapist physiotherapist) {
        if (physiotherapist == null) {
            throw new IllegalArgumentException("physiotherapist cannot be null");
        }

        physiotherapists.add(physiotherapist);

        auditLogger.record(new AuditEvent(
                Instant.now(),
                AuditEventType.PHYSIOTHERAPIST_ADDED,
                Map.of(
                        "physioId", physiotherapist.getId(),
                        "physioName", physiotherapist.getName()
                )
        ));
    }

    public void listPhysiotherapists() {
        if (physiotherapists.isEmpty()) {
            System.out.println("No physiotherapists available.");
        } else {
            physiotherapists.forEach(System.out::println);
        }
    }

    private Physiotherapist findPhysiotherapistByName(String name) {
        return physiotherapists.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    // ----------------------------
    // Appointment Booking
    // ----------------------------

    public void bookAppointment(String patientId, String physiotherapistName, String treatmentName, String dateTime) {
        if (patientId == null || physiotherapistName == null || treatmentName == null || dateTime == null) {
            throw new IllegalArgumentException("Booking parameters cannot be null");
        }

        Patient patient = findPatientById(patientId);

        if (patient == null) {
            auditLogger.record(new AuditEvent(
                    Instant.now(),
                    AuditEventType.BOOKING_REJECTED_PATIENT_NOT_FOUND,
                    Map.of("patientId", patientId, "dateTime", dateTime)
            ));
            return;
        }

        Physiotherapist physio = findPhysiotherapistByName(physiotherapistName);

        if (physio == null) {
            auditLogger.record(new AuditEvent(
                    Instant.now(),
                    AuditEventType.BOOKING_REJECTED_PHYSIO_NOT_FOUND,
                    Map.of(
                            "patientId", patientId,
                            "physioName", physiotherapistName,
                            "dateTime", dateTime
                    )
            ));
            return;
        }

        boolean conflict = appointments.stream().anyMatch(a ->
                a.getPatient().getId().equals(patientId)
                        && a.getTreatment().getDateTime().equals(dateTime)
        );

        if (conflict) {
            auditLogger.record(new AuditEvent(
                    Instant.now(),
                    AuditEventType.BOOKING_REJECTED_CONFLICT,
                    Map.of(
                            "patientId", patientId,
                            "physioName", physiotherapistName,
                            "dateTime", dateTime
                    )
            ));
            throw new IllegalStateException("Appointment conflict");
        }

        String appointmentId = generateAppointmentId();
        Treatment treatment = new Treatment(treatmentName, dateTime);
        Appointment appointment = new Appointment(appointmentId, patient, physio, treatment);

        physio.addAppointment(appointment);
        appointments.add(appointment);

        auditLogger.record(new AuditEvent(
                Instant.now(),
                AuditEventType.APPOINTMENT_BOOKED,
                Map.of(
                        "appointmentId", appointmentId,
                        "patientId", patientId,
                        "physioId", physio.getId(),
                        "physioName", physio.getName(),
                        "treatment", treatmentName,
                        "dateTime", dateTime
                )
        ));
    }

    // ----------------------------
    // Appointment Management
    // ----------------------------

    public void cancelAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(a -> {
                    a.cancel();

                    auditLogger.record(new AuditEvent(
                            Instant.now(),
                            AuditEventType.APPOINTMENT_CANCELLED,
                            Map.of("appointmentId", appointmentId, "status", a.getStatus())
                    ));
                });
    }

    public void attendAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(a -> {
                    a.attend();

                    auditLogger.record(new AuditEvent(
                            Instant.now(),
                            AuditEventType.APPOINTMENT_ATTENDED,
                            Map.of("appointmentId", appointmentId, "status", a.getStatus())
                    ));
                });
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    // ----------------------------
    // Report
    // ----------------------------
    public String buildReport() {
        StringBuilder report = new StringBuilder();

        report.append("=== Treatment Report ===").append(System.lineSeparator());

        report.append(System.lineSeparator());
        report.append("Patients:").append(System.lineSeparator());

        if (patients.isEmpty()) {
            report.append("No patients registered.").append(System.lineSeparator());
        } else {
            for (Patient patient : patients) {
                report.append("Patient: ")
                        .append(patient.getName())
                        .append(System.lineSeparator());
            }
        }

        report.append(System.lineSeparator());
        report.append("Physiotherapists:").append(System.lineSeparator());

        if (physiotherapists.isEmpty()) {
            report.append("No physiotherapists registered.").append(System.lineSeparator());
        } else {
            for (Physiotherapist physiotherapist : physiotherapists) {
                report.append("Physiotherapist: ")
                        .append(physiotherapist.getName())
                        .append(System.lineSeparator());
            }
        }

        report.append(System.lineSeparator());
        report.append("Appointments:").append(System.lineSeparator());

        if (appointments.isEmpty()) {
            report.append("No appointments booked.").append(System.lineSeparator());
        } else {
            for (Appointment appointment : appointments) {
                report.append("Appointment ID: ")
                        .append(appointment.getId())
                        .append(System.lineSeparator());

                report.append("Patient: ")
                        .append(appointment.getPatient().getName())
                        .append(System.lineSeparator());

                report.append("Physiotherapist: ")
                        .append(appointment.getPhysiotherapistName())
                        .append(System.lineSeparator());

                report.append("Treatment: ")
                        .append(appointment.getTreatment().getName())
                        .append(System.lineSeparator());

                report.append("Date/Time: ")
                        .append(appointment.getTreatment().getDateTime())
                        .append(System.lineSeparator());

                report.append("Status: ")
                        .append(appointment.getStatus())
                        .append(System.lineSeparator());
            }
        }

        report.append(System.lineSeparator());
        report.append("=== Physiotherapists by Appointments Attended ===").append(System.lineSeparator());

        if (physiotherapists.isEmpty()) {
            report.append("No physiotherapists available.").append(System.lineSeparator());
        } else {
            for (Physiotherapist physiotherapist : physiotherapists) {
                long attendedCount = appointments.stream()
                        .filter(appointment -> appointment.getPhysiotherapistId().equals(physiotherapist.getId()))
                        .filter(appointment -> "attended".equalsIgnoreCase(appointment.getStatus()))
                        .count();

                report.append(physiotherapist.getName())
                        .append(": ")
                        .append(attendedCount)
                        .append(" attended appointment(s)")
                        .append(System.lineSeparator());
            }
        }

        return report.toString();
    }

    public void printReport() {
        System.out.println(buildReport());
    }

    private String generateAppointmentId() {
        return "A" + (appointmentCounter++);
    }
}