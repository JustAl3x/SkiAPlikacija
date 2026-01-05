package com.example.skiapplicationfinal.data;

public class Track {
    private final String type;
    private final double lengthKm;

    public Track(String type, double lengthKm) {
        this.type = type;
        this.lengthKm = lengthKm;
    }

    public String getType() { return type; }
    public double getLengthKm() { return lengthKm; }
}