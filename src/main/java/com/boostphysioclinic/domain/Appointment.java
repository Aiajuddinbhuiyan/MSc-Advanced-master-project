package com.boostphysioclinic.domain;

public class Appointment {

    private final String id;
    private final Patient patient;
    private final Physiotherapist physiotherapist;
    private final Treatment treatment;
    private String status;

    public Appointment(String id, Patient patient, Physiotherapist physiotherapist, Treatment treatment) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Appointment id cannot be null or blank");
        }

        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null");
        }

        if (physiotherapist == null) {
            throw new IllegalArgumentException("Physiotherapist cannot be null");
        }

        if (treatment == null) {
            throw new IllegalArgumentException("Treatment cannot be null");
        }

        this.id = id;
        this.patient = patient;
        this.physiotherapist = physiotherapist;
        this.treatment = treatment;
        this.status = "booked";
    }

    public String getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public Physiotherapist getPhysiotherapist() {
        return physiotherapist;
    }

    public String getPhysiotherapistId() {
        return physiotherapist.getId();
    }

    public String getPhysiotherapistName() {
        return physiotherapist.getName();
    }

    public Treatment getTreatment() {
        return treatment;
    }

    public String getStatus() {
        return status;
    }

    public void cancel() {
        this.status = "cancelled";
    }

    public void attend() {
        this.status = "attended";
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", patient=" + patient.getName() +
                ", physiotherapist=" + physiotherapist.getName() +
                ", treatment=" + treatment.getName() +
                ", dateTime=" + treatment.getDateTime() +
                ", status='" + status + '\'' +
                '}';
    }
}