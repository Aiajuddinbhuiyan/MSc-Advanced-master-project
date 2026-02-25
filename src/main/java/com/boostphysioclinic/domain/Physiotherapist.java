package com.boostphysioclinic.domain;

import java.util.ArrayList;
import java.util.List;

public class Physiotherapist {
    private String id;
    private String name;
    private String address;
    private String phone;
    private List<String> expertise;
    private List<Appointment> timetable;

    public Physiotherapist(String id, String name, String address, String phone, List<String> expertise) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.expertise = expertise;
        this.timetable = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<Appointment> getTimetable() {
        return timetable;
    }

    public void addAppointment(Appointment appointment) {
        timetable.add(appointment);
    }

    @Override
    public String toString() {
        return String.format("Physiotherapist ID: %s, Name: %s, Expertise: %s", id, name, expertise);
    }
}