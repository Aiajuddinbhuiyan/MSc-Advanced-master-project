package com.boostphysioclinic.domain;

public class Treatment {
    private String name;
    private String dateTime;

    public Treatment(String name, String dateTime) {
        this.name = name;
        this.dateTime = dateTime;
    }

    public String getName() {
        return name;
    }

    public String getDateTime() {
        return dateTime;
    }

    @Override
    public String toString() {
        return String.format("Treatment: %s, Date/Time: %s", name, dateTime);
    }
}