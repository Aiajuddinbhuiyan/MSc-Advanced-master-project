package com.boostphysioclinic.domain;

public final class Appointment {
    private final String id;
    private final Patient patient;

    // Store immutable values (avoids EI/EI2 SpotBugs exposure)
    private final String physiotherapistId;
    private final String physiotherapistName;

    private final Treatment treatment;
    private String status;

    public Appointment(String id,
                       Patient patient,
                       Physiotherapist physiotherapist,
                       Treatment treatment) {

        // IMPORTANT: throw IllegalArgumentException (matches your tests)
        if (id == null) throw new IllegalArgumentException("id cannot be null");
        if (patient == null) throw new IllegalArgumentException("patient cannot be null");
        if (physiotherapist == null) throw new IllegalArgumentException("physiotherapist cannot be null");
        if (treatment == null) throw new IllegalArgumentException("treatment cannot be null");

        this.id = id;
        this.patient = patient;
        this.physiotherapistId = physiotherapist.getId();
        this.physiotherapistName = physiotherapist.getName();
        this.treatment = treatment;
        this.status = "booked";
    }

    public void attend() {
        this.status = "attended";
    }

    public void cancel() {
        this.status = "cancelled";
    }

    public String getStatus() {
        return status;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getPhysiotherapistId() {
        return physiotherapistId;
    }

    public String getPhysiotherapistName() {
        return physiotherapistName;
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
                "Appointment ID: %s, Patient: %s, Physiotherapist: %s, Treatment: %s, Date/Time: %s, Status: %s",
                id,
                patient.getName(),
                physiotherapistName,
                treatment.getName(),
                treatment.getDateTime(),
                status
        );
    }
}