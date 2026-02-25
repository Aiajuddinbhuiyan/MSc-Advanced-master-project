package com.boostphysioclinic.domain;

public class Appointment {
    private String id;
    private Patient patient;
    private Physiotherapist physiotherapist;
    private Treatment treatment;
    private String status;

    public Appointment(String id, Patient patient, Physiotherapist physiotherapist, Treatment treatment) {
        this.id = id;
        this.patient = patient;
        this.physiotherapist = physiotherapist;
        this.treatment = treatment;
        this.status = "booked"; // Default status is "booked"
    }

    public void attend() {
        this.status = "attended"; // Mark as attended
    }

    public void cancel() {
        this.status = "cancelled"; // Mark as cancelled
    }

    public String getStatus() {
        return status;
    }

    public Patient getPatient() {
        return patient;
    }

    public Physiotherapist getPhysiotherapist() {
        return physiotherapist;
    }

    public Treatment getTreatment() {
        return treatment;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return String.format(
                "Appointment ID: %s, Patient: %s, Treatment: %s, Date/Time: %s, Status: %s",
                id,
                patient.getName(),
                treatment.getName(),
                treatment.getDateTime(),
                status
        );
    }
}