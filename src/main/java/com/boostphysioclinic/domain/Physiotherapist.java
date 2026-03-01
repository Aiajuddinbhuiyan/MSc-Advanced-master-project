package com.boostphysioclinic.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Physiotherapist {
    private final String id;
    private final String name;
    private final String address;
    private final String phone;

    // store a defensive copy
    private final List<String> expertise;

    // internal mutable list, exposed as unmodifiable view
    private final List<Appointment> timetable;

    public Physiotherapist(String id, String name, String address, String phone, List<String> expertise) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.address = Objects.requireNonNull(address, "address");
        this.phone = Objects.requireNonNull(phone, "phone");
        this.expertise = List.copyOf(Objects.requireNonNull(expertise, "expertise"));
        this.timetable = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public List<String> getExpertise() {
        return expertise; // already immutable due to List.copyOf
    }

    public List<Appointment> getTimetable() {
        return Collections.unmodifiableList(timetable);
    }

    public void addAppointment(Appointment appointment) {
        timetable.add(Objects.requireNonNull(appointment, "appointment"));
    }

    @Override
    public String toString() {
        return String.format("Physiotherapist ID: %s, Name: %s, Expertise: %s", id, name, expertise);
    }
}