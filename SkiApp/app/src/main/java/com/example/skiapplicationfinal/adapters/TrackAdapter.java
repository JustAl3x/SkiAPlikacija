package com.example.skiapplicationfinal.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.skiapplicationfinal.R;
import com.example.skiapplicationfinal.data.Track;
import java.util.List;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.ViewHolder> {

    private final List<Track> tracks;

    public TrackAdapter(List<Track> tracks) {
        this.tracks = tracks;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_track_detail, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Track track = tracks.get(position);
        holder.tvType.setText(track.getType().toUpperCase());
        holder.tvDistance.setText(String.format("%.1f km", track.getLengthKm()));
        
        // Color coding based on type
        int color = 0xFF000000;
        switch (track.getType().toLowerCase()) {
            case "blue": color = 0xFF2196F3; break;
            case "red": color = 0xFFF44336; break;
            case "black": color = 0xFF000000; break;
        }
        holder.tvType.setTextColor(color);
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvDistance;

        ViewHolder(View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tv_track_type_indicator);
            tvDistance = itemView.findViewById(R.id.tv_track_distance);
        }
    }
}