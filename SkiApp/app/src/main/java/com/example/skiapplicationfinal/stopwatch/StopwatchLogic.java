package com.example.skiapplicationfinal.stopwatch;

import com.example.skiapplicationfinal.data.DataSource;
import com.example.skiapplicationfinal.data.SkiResort;
import com.example.skiapplicationfinal.data.Track;

import java.util.concurrent.TimeUnit;

/**
 * Manages the timing, state, and calculation for the stopwatch feature.
 */
public class StopwatchLogic {

    private long startTime = 0;
    private long elapsedTime = 0;
    private boolean isRunning = false;

    private SkiResort selectedResort;
    private Track selectedTrack;
    private double customDistance = 0;
    private boolean useCustomDistance = false;
    
    public StopwatchLogic() {}

    // --- State Selection ---
    
    public void setSelection(String resortId, double trackLengthKm) {
        this.selectedResort = DataSource.findResortById(resortId);
        if (this.selectedResort != null) {
            this.selectedTrack = DataSource.findTrackByLength(this.selectedResort, trackLengthKm);
            this.useCustomDistance = false;
        } else {
            this.selectedTrack = null;
            this.useCustomDistance = false;
        }
    }
    
    public void setCustomDistance(String resortId, double distanceKm) {
        if (resortId != null && !resortId.isEmpty()) {
            this.selectedResort = DataSource.findResortById(resortId);
        } else {
            this.selectedResort = null; // Allow custom distance without resort
        }
        this.customDistance = distanceKm;
        this.useCustomDistance = true;
        this.selectedTrack = null; // Clear selected track when using custom
    }
    
    public void setCustomDistanceOnly(double distanceKm) {
        this.selectedResort = null;
        this.customDistance = distanceKm;
        this.useCustomDistance = true;
        this.selectedTrack = null;
    }

    public Track getSelectedTrack() {
        if (useCustomDistance && customDistance > 0) {
            // Return a dummy track for custom distance
            return new Track("Custom", customDistance);
        }
        return selectedTrack;
    }
    
    public boolean hasValidDistance() {
        return (selectedTrack != null) || (useCustomDistance && customDistance > 0);
    }
    
    // --- Timing Control ---

    public synchronized void start() {
        if (!isRunning) {
            startTime = System.currentTimeMillis();
            isRunning = true;
        }
    }

    public synchronized void stop() {
        if (isRunning) {
            elapsedTime += (System.currentTimeMillis() - startTime);
            isRunning = false;
        }
    }

    public synchronized void reset() {
        elapsedTime = 0;
        startTime = 0;
        isRunning = false;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public long getElapsedTimeMillis() {
        if (isRunning) {
            return elapsedTime + (System.currentTimeMillis() - startTime);
        }
        return elapsedTime;
    }
    
    // --- Calculation ---

    public StopwatchResult calculateResult() {
        stop();
        
        double distance;
        String trackType;
        
        if (useCustomDistance && customDistance > 0) {
            distance = customDistance;
            trackType = "Custom Track";
        } else if (selectedTrack != null) {
            distance = selectedTrack.getLengthKm();
            trackType = selectedTrack.getType() + " Track";
        } else {
            return null;
        }
        
        if (getElapsedTimeMillis() == 0 || distance <= 0) {
            return null;
        }

        long totalTimeMillis = getElapsedTimeMillis();
        
        // Speed (km/h) = Distance (km) / Time (h)
        double timeHours = totalTimeMillis / 3600000.0;
        if (timeHours <= 0) {
            return null;
        }
        double averageSpeedKmh = distance / timeHours;

        String resortName = (selectedResort != null) ? selectedResort.getName() : "Custom Run";

        return new StopwatchResult(
                resortName,
                trackType,
                distance,
                totalTimeMillis,
                averageSpeedKmh
        );
    }
    
    // Simple POJO for result (must be defined or imported)
    public static class StopwatchResult {
        private final String resortName;
        private final String trackType;
        private final double trackLengthKm;
        private final long timeMillis;
        private final double averageSpeedKmh;

        public StopwatchResult(String resortName, String trackType, double trackLengthKm, long timeMillis, double averageSpeedKmh) {
            this.resortName = resortName;
            this.trackType = trackType;
            this.trackLengthKm = trackLengthKm;
            this.timeMillis = timeMillis;
            this.averageSpeedKmh = averageSpeedKmh;
        }

        public String getFormattedTime() {
            long hours = TimeUnit.MILLISECONDS.toHours(timeMillis);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(timeMillis) % 60;
            long seconds = TimeUnit.MILLISECONDS.toSeconds(timeMillis) % 60;
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }

        public String getFormattedSpeed() {
            return String.format("%.2f km/h", averageSpeedKmh);
        }
        
        public String getTrackInfo() {
            return String.format("%.1f km (%s)", trackLengthKm, trackType);
        }
        
        public String getResortName() { return resortName; }
    }
}