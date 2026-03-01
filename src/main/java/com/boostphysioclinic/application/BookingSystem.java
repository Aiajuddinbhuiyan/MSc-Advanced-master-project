package com.boostphysioclinic.application;

import com.boostphysioclinic.domain.Appointment;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import com.boostphysioclinic.domain.Treatment;
import java.util.*;

public class BookingSystem {

    private final List<Patient> patients;
    private final List<Physiotherapist> physiotherapists;
    private final List<Appointment> appointments;
    private int appointmentCounter;

    public BookingSystem() {
        this.patients = new ArrayList<>();
        this.physiotherapists = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.appointmentCounter = 1;
    }

    // ----------------------------
    // Patient Methods
    // ----------------------------

    public void addPatient(Patient patient) {
        if (patient == null) throw new IllegalArgumentException("patient cannot be null");
        patients.add(patient);
    }

    public void removePatient(String patientId) {
        patients.removeIf(p -> p.getId().equals(patientId));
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
        if (physiotherapist == null) throw new IllegalArgumentException("physiotherapist cannot be null");
        physiotherapists.add(physiotherapist);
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
    public void bookAppointment(String patientId,
                                String physiotherapistName,
                                String treatmentName,
                                String dateTime) {

        if (patientId == null || physiotherapistName == null || treatmentName == null || dateTime == null) {
            throw new IllegalArgumentException("Booking parameters cannot be null");
        }

        Patient patient = findPatientById(patientId);
        Physiotherapist physio = findPhysiotherapistByName(physiotherapistName);

        // your earlier tests expect "silent fail" for not found
        if (patient == null || physio == null) {
            return;
        }

        // Conflict check: same patient + same date/time
        boolean conflict = appointments.stream().anyMatch(a ->
                a.getPatient().getId().equals(patientId) &&
                        a.getTreatment().getDateTime().equals(dateTime)
        );

        if (conflict) {
            throw new IllegalStateException("Appointment conflict");
        }

        String appointmentId = generateAppointmentId();
        Treatment treatment = new Treatment(treatmentName, dateTime);

        Appointment appointment = new Appointment(appointmentId, patient, physio, treatment);

        physio.addAppointment(appointment);
        appointments.add(appointment);
    }

    // ----------------------------
    // Appointment Management
    // ----------------------------

    public void cancelAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(Appointment::cancel);
    }

    public void attendAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(Appointment::attend);
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    // ----------------------------
    // Reporting
    // ----------------------------
    public String buildReport() {
        StringBuilder sb = new StringBuilder();

        sb.append("=== Treatment Report ===\n");

        for (Physiotherapist physio : physiotherapists) {
            sb.append("Physiotherapist: ").append(physio.getName()).append("\n");
            for (Appointment appt : physio.getTimetable()) {
                sb.append(appt).append("\n");
            }
        }

        sb.append("\n=== Physiotherapists by Appointments Attended ===\n");

        physiotherapists.stream()
                .sorted(Comparator.comparingLong((Physiotherapist p) ->
                        p.getTimetable().stream()
                                .filter(a -> "attended".equals(a.getStatus()))
                                .count()
                ).reversed())
                .forEach(p -> sb.append(p.getName()).append("\n"));

        return sb.toString();
    }

    public void printReport() {
        System.out.print(buildReport());
    }

    private String generateAppointmentId() {
        return "A" + (appointmentCounter++);
    }
}