package com.boostphysioclinic.application;

import com.boostphysioclinic.domain.Appointment;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import com.boostphysioclinic.domain.Treatment;

import java.util.*;

public class BookingSystem {
    private List<Patient> patients;
    private List<Physiotherapist> physiotherapists;
    private List<Appointment> appointments;
    private int appointmentCounter; // Counter for generating sequential appointment IDs

    public BookingSystem() {
        this.patients = new ArrayList<>();
        this.physiotherapists = new ArrayList<>();
        this.appointments = new ArrayList<>();
        this.appointmentCounter = 1; // Initialize the counter
    }

    // Add a patient
    public void addPatient(Patient patient) {
        patients.add(patient);
        System.out.println("Added patient: " + patient);
    }

    // Remove a patient
    public void removePatient(String patientId) {
        patients.removeIf(p -> p.getId().equals(patientId));
        System.out.println("Removed patient with ID: " + patientId);
    }

    // Add a physiotherapist
    public void addPhysiotherapist(Physiotherapist physiotherapist) {
        physiotherapists.add(physiotherapist);
        System.out.println("Added physiotherapist: " + physiotherapist);
    }

    // Book an appointment
    public void bookAppointment(String patientId, String physioName, String treatmentName, String dateTime) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            System.out.println("Patient not found!");
            return;
        }

        Physiotherapist physiotherapist = findPhysiotherapistByName(physioName);
        if (physiotherapist == null) {
            System.out.println("Physiotherapist not found!");
            return;
        }

        // Check for conflicts
        if (appointments.stream().anyMatch(a ->
                a.getPatient().getId().equals(patientId) &&
                        a.getTreatment().getDateTime().equals(dateTime))) {
            System.out.println("Appointment conflict for the patient!");
            return;
        }

        Treatment treatment = new Treatment(treatmentName, dateTime);
        String appointmentId = generateAppointmentId(); // Generate a sequential ID
        Appointment appointment = new Appointment(appointmentId, patient, physiotherapist, treatment);

        physiotherapist.addAppointment(appointment);
        appointments.add(appointment);
        System.out.println("Booked appointment: " + appointment);
    }

    // Cancel an appointment
    public void cancelAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(Appointment::cancel);
    }

    // Attend an appointment
    public void attendAppointment(String appointmentId) {
        appointments.stream()
                .filter(a -> a.getId().equals(appointmentId))
                .findFirst()
                .ifPresent(Appointment::attend);
    }

    // Print a report
    public void printReport() {
        System.out.println("=== Treatment Report ===");

        physiotherapists.forEach(physio -> {
            System.out.println("Physiotherapist: " + physio.getName());
            physio.getTimetable().forEach(System.out::println);
        });

        System.out.println("\n=== Physiotherapists by Appointments Attended ===");
        physiotherapists.stream()
                .sorted(Comparator.comparingInt((Physiotherapist p) ->
                        (int) p.getTimetable().stream().filter(a -> a.getStatus().equals("attended")).count()).reversed())
                .forEach(p -> System.out.println(p.getName()));
    }

    // List all patients
    public void listPatients() {
        System.out.println("\n=== List of Patients ===");
        if (patients.isEmpty()) {
            System.out.println("No patients available.");
        } else {
            patients.forEach(System.out::println);
        }
    }

    // List all physiotherapists
    public void listPhysiotherapists() {
        System.out.println("\n=== List of Physiotherapists ===");
        if (physiotherapists.isEmpty()) {
            System.out.println("No physiotherapists available.");
        } else {
            physiotherapists.forEach(System.out::println);
        }
    }

    // Generate a sequential appointment ID
    private String generateAppointmentId() {
        return "A" + (appointmentCounter++);
    }

    // Public helper method to find a patient by ID
    public Patient findPatientById(String id) {
        return patients.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    // Helper method to find a physiotherapist by name
    private Physiotherapist findPhysiotherapistByName(String name) {
        return physiotherapists.stream().filter(p -> p.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }
}