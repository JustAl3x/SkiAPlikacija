package com.example.skiapplicationfinal.data;

import java.util.Arrays;
import java.util.List;

public class DataSource {

    public static List<SkiResort> getSkiResorts() {
        return Arrays.asList(
            new SkiResort("VT", "Val Thorens", "🇫🇷", 150.0, 38, "https://picsum.photos/600/400?random=1",
                "The highest resort in Europe, offering vast terrain and reliable snow conditions.",
                Arrays.asList(new Track("Blue", 30.5), new Track("Red", 60.0), new Track("Black", 15.2))),
            new SkiResort("ZM", "Zermatt", "🇨🇭", 360.0, 54, "https://picsum.photos/600/400?random=2",
                "Home to the iconic Matterhorn and offering some of the longest vertical descents.",
                Arrays.asList(new Track("Blue", 85.0), new Track("Red", 150.0), new Track("Black", 45.5))),
            new SkiResort("WB", "Whistler Blackcomb", "🇨🇦", 325.0, 38, "https://picsum.photos/600/400?random=3",
                "North America's largest ski resort, famous for its extensive terrain.",
                Arrays.asList(new Track("Blue", 100.0), new Track("Red", 120.0), new Track("Black", 50.0))),
            new SkiResort("AS", "Aspen Snowmass", "🇺🇸", 334.0, 41, "https://picsum.photos/600/400?random=4",
                "A collection of four distinct mountains offering varied terrain and luxury lodging.",
                Arrays.asList(new Track("Blue", 110.0), new Track("Red", 130.0), new Track("Black", 60.0))),
            new SkiResort("NK", "Niseko United", "🇯🇵", 210.0, 30, "https://picsum.photos/600/400?random=5",
                "World-renowned for its deep, consistent powder snow (Japow).",
                Arrays.asList(new Track("Blue", 55.0), new Track("Red", 90.0), new Track("Black", 25.0))),
            new SkiResort("CV", "Courchevel", "🇫🇷", 600.0, 179, "https://picsum.photos/600/400?random=6",
                "Part of Les Trois Vallées, known for its grooming and luxury accommodations.",
                Arrays.asList(new Track("Blue", 200.0), new Track("Red", 300.0), new Track("Black", 50.0)))
        );
    }

    public static SkiResort findResortById(String id) {
        return getSkiResorts().stream().filter(r -> r.getId().equals(id)).findFirst().orElse(null);
    }

    public static Track findTrackByLength(SkiResort resort, double length) {
        return resort.getTracks().stream().filter(t -> t.getLengthKm() == length).findFirst().orElse(null);
    }
}