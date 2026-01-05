package com.example.skiapplicationfinal;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.skiapplicationfinal.adapters.TrackAdapter;
import com.example.skiapplicationfinal.data.DataSource;
import com.example.skiapplicationfinal.data.SkiResort;
import com.squareup.picasso.Picasso;

public class DetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String resortId = getIntent().getStringExtra("RESORT_ID");
        SkiResort resort = DataSource.findResortById(resortId);

        if (resort != null) {
            ImageView resortImage = findViewById(R.id.resort_image);
            if (resortImage != null && resort.getImageUrl() != null) {
                Picasso.get().load(resort.getImageUrl())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_dialog_alert)
                        .into(resortImage);
            }

            TextView nameTv = findViewById(R.id.tv_detail_name);
            if (nameTv != null) nameTv.setText(resort.getName());

            TextView flagTv = findViewById(R.id.tv_detail_flag);
            if (flagTv != null) flagTv.setText(resort.getCountryFlagEmoji());

            TextView descTv = findViewById(R.id.tv_detail_description);
            if (descTv != null) descTv.setText(resort.getDescription());

            TextView lengthTv = findViewById(R.id.tv_detail_length);
            if (lengthTv != null) lengthTv.setText("Total Tracks: " + resort.getTotalLengthKm() + " km");

            TextView liftsTv = findViewById(R.id.tv_detail_lifts);
            if (liftsTv != null) liftsTv.setText("Lifts: " + resort.getLiftCount());

            RecyclerView trackRecycler = findViewById(R.id.tracks_recycler_view);
            if (trackRecycler != null) {
                trackRecycler.setLayoutManager(new LinearLayoutManager(this));
                trackRecycler.setAdapter(new TrackAdapter(resort.getTracks()));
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
}