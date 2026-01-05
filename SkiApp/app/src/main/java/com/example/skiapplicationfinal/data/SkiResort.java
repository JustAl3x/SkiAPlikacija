package com.example.skiapplicationfinal.data;

import java.util.List;

public class SkiResort {
    private final String id;
    private final String name;
    private final String countryFlagEmoji;
    private final double totalLengthKm;
    private final int liftCount;
    private final String imageUrl;
    private final String description;
    private final List<Track> tracks;

    public SkiResort(String id, String name, String countryFlagEmoji, double totalLengthKm, int liftCount, String imageUrl, String description, List<Track> tracks) {
        this.id = id;
        this.name = name;
        this.countryFlagEmoji = countryFlagEmoji;
        this.totalLengthKm = totalLengthKm;
        this.liftCount = liftCount;
        this.imageUrl = imageUrl;
        this.description = description;
        this.tracks = tracks;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCountryFlagEmoji() { return countryFlagEmoji; }
    public double getTotalLengthKm() { return totalLengthKm; }
    public int getLiftCount() { return liftCount; }
    public String getImageUrl() { return imageUrl; }
    public String getDescription() { return description; }
    public List<Track> getTracks() { return tracks; }
}