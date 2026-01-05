package com.example.skiapplicationfinal.stopwatch;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.example.skiapplicationfinal.R;
import com.example.skiapplicationfinal.data.DataSource;
import com.example.skiapplicationfinal.data.SkiResort;
import com.example.skiapplicationfinal.data.Track;
import java.util.List;
import java.util.stream.Collectors;

public class StopwatchActivity extends AppCompatActivity {

    private StopwatchLogic logic;
    private TextView tvDisplay;
    private Button btnStartStop, btnReset;
    private View resultsLayout;
    private AutoCompleteTextView spinnerResort, spinnerTrack;
    private EditText etCustomDistance;
    private SkiResort currentResort;
    
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (logic != null && logic.isRunning()) {
                updateDisplay();
                handler.postDelayed(this, 100); 
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stopwatch);

        logic = new StopwatchLogic();
        tvDisplay = findViewById(R.id.tv_stopwatch_display);
        btnStartStop = findViewById(R.id.btn_start_stop);
        btnReset = findViewById(R.id.btn_reset);
        resultsLayout = findViewById(R.id.results_layout);
        spinnerResort = findViewById(R.id.spinner_resort);
        spinnerTrack = findViewById(R.id.spinner_track);
        etCustomDistance = findViewById(R.id.et_custom_distance);
        
        Toolbar toolbar = findViewById(R.id.stopwatch_toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary)); 
        }

        setupSpinners();
        setupCustomDistanceListener();

        btnStartStop.setOnClickListener(v -> {
            if (!hasValidDistance()) {
                Toast.makeText(this, "Please select or enter a track distance first.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (logic.isRunning()) {
                stopTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> {
            logic.reset();
            updateDisplay();
            resultsLayout.setVisibility(View.GONE);
            btnStartStop.setText("START");
            etCustomDistance.setText("");
            spinnerTrack.setText("", false);
        });
        
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("START_RESORT_ID")) {
            String resortId = intent.getStringExtra("START_RESORT_ID");
            SkiResort resort = DataSource.findResortById(resortId);
            if (resort != null) {
                spinnerResort.setText(resort.getName(), false);
                setupTrackSpinner(resort);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupSpinners() {
        List<SkiResort> resorts = DataSource.getSkiResorts();
        List<String> resortNames = resorts.stream().map(SkiResort::getName).collect(Collectors.toList());
        
        ArrayAdapter<String> resortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, resortNames);
        spinnerResort.setAdapter(resortAdapter);

        spinnerResort.setOnItemClickListener((parent, view, position, id) -> {
            String selectedName = (String) parent.getItemAtPosition(position);
            SkiResort selected = DataSource.getSkiResorts().stream()
                    .filter(r -> r.getName().equals(selectedName))
                    .findFirst().orElse(null);
            if (selected != null) {
                currentResort = selected;
                setupTrackSpinner(selected);
            }
        });
        
        // Enable text input in spinner
        spinnerTrack.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                spinnerTrack.showDropDown();
            }
        });
    }
    
    private void setupCustomDistanceListener() {
        etCustomDistance.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString().trim();
                if (!text.isEmpty()) {
                    try {
                        double distance = Double.parseDouble(text);
                        if (distance > 0) {
                            // Clear spinner selection when custom distance is entered
                            spinnerTrack.setText("", false);
                            if (currentResort != null) {
                                logic.setCustomDistance(currentResort.getId(), distance);
                            } else {
                                // Allow custom distance without resort
                                logic.setCustomDistanceOnly(distance);
                            }
                        }
                    } catch (NumberFormatException e) {
                        // Invalid number, ignore
                    }
                } else {
                    // Clear custom distance when text is empty
                    logic.setCustomDistanceOnly(0);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private boolean hasValidDistance() {
        // Check if custom distance is entered (works with or without resort)
        String customText = etCustomDistance.getText().toString().trim();
        if (!customText.isEmpty()) {
            try {
                double distance = Double.parseDouble(customText);
                if (distance > 0) {
                    return true; // Custom distance is valid even without resort
                }
            } catch (NumberFormatException e) {
                // Invalid number
            }
        }
        // Check if track is selected from spinner (and has text entered)
        String trackText = spinnerTrack.getText().toString().trim();
        if (!trackText.isEmpty() && logic.hasValidDistance()) {
            return true;
        }
        return false;
    }

    private void setupTrackSpinner(SkiResort resort) {
        List<String> trackStrings = resort.getTracks().stream()
                .map(t -> t.getLengthKm() + " km (" + t.getType() + ")")
                .collect(Collectors.toList());
        
        ArrayAdapter<String> trackAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, trackStrings);
        spinnerTrack.setAdapter(trackAdapter);
        spinnerTrack.setText("", false);
        
        logic.setSelection(resort.getId(), 0); 
        
        spinnerTrack.setOnItemClickListener((parent, view, position, id) -> {
            Track track = resort.getTracks().get(position);
            logic.setSelection(resort.getId(), track.getLengthKm());
            // Clear custom distance when spinner is selected
            etCustomDistance.setText("");
            btnStartStop.setText("START");
            resultsLayout.setVisibility(View.GONE);
        });
    }

    private void startTimer() {
        if (!hasValidDistance()) {
            Toast.makeText(this, "Please select or enter a track distance.", Toast.LENGTH_SHORT).show();
            return;
        }
        logic.start();
        btnStartStop.setText("STOP");
        resultsLayout.setVisibility(View.GONE);
        handler.post(timerRunnable);
    }

    private void stopTimer() {
        logic.stop();
        btnStartStop.setText("START");
        handler.removeCallbacks(timerRunnable);
        displayResults();
    }

    private void updateDisplay() {
        long millis = logic.getElapsedTimeMillis();
        long totalSeconds = millis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        
        tvDisplay.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }

    private void displayResults() {
        StopwatchLogic.StopwatchResult result = logic.calculateResult();
        if (result != null) {
            resultsLayout.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tv_result_resort)).setText("Resort: " + result.getResortName());
            ((TextView) findViewById(R.id.tv_result_track)).setText(result.getTrackInfo());
            ((TextView) findViewById(R.id.tv_result_time)).setText("Time: " + result.getFormattedTime());
            ((TextView) findViewById(R.id.tv_result_speed)).setText("Avg Speed: " + result.getFormattedSpeed());
        }
    }
}