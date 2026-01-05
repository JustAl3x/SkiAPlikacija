package com.example.skiapplicationfinal.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.skiapplicationfinal.MainActivity;
import com.example.skiapplicationfinal.R;
import com.example.skiapplicationfinal.data.FavoriteManager;
import com.example.skiapplicationfinal.data.SkiResort;
import java.util.List;

public class ResortAdapter extends RecyclerView.Adapter<ResortAdapter.ViewHolder> {

    private final List<SkiResort> resorts;
    private final OnResortClickListener listener;
    private final OnStopwatchButtonClickListener stopwatchListener;
    private final OnFavoriteClickListener favoriteListener;
    private final FavoriteManager favoriteManager;

    public interface OnResortClickListener {
        void onResortClick(SkiResort resort);
    }
    
    public interface OnStopwatchButtonClickListener {
        void onStopwatchButtonClick(SkiResort resort);
    }
    
    public interface OnFavoriteClickListener {
        void onFavoriteClick(SkiResort resort, boolean isFavorite);
    }

    public ResortAdapter(List<SkiResort> resorts, MainActivity mainActivity) {
        this.resorts = resorts;
        // MainActivity implements all interfaces, so we cast safely.
        this.listener = mainActivity;
        this.stopwatchListener = mainActivity;
        this.favoriteListener = mainActivity;
        this.favoriteManager = new FavoriteManager(mainActivity);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resort, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SkiResort resort = resorts.get(position);
        holder.tvName.setText(resort.getName());
        holder.tvFlag.setText(resort.getCountryFlagEmoji());
        holder.tvTrackLength.setText(String.format("%.1f km", resort.getTotalLengthKm()));
        holder.tvLiftCount.setText(String.format("%d Lifts", resort.getLiftCount()));
        
        // Update favorite icon
        boolean isFavorite = favoriteManager.isFavorite(resort.getId());
        updateFavoriteIcon(holder.ivFavorite, isFavorite);
        
        // Favorite button click - toggle favorite
        holder.ivFavorite.setOnClickListener(v -> {
            favoriteManager.toggleFavorite(resort.getId());
            boolean newFavoriteStatus = favoriteManager.isFavorite(resort.getId());
            updateFavoriteIcon(holder.ivFavorite, newFavoriteStatus);
            if (favoriteListener != null) {
                favoriteListener.onFavoriteClick(resort, newFavoriteStatus);
            }
        });
        
        // Stopwatch button click - otvara StopwatchActivity
        if (stopwatchListener != null) {
            holder.btnStopwatch.setOnClickListener(v -> {
                stopwatchListener.onStopwatchButtonClick(resort);
            });
        } else {
            holder.btnStopwatch.setVisibility(View.GONE);
        }
        
        // Card item click - otvara DetailsActivity
        holder.cardView.setOnClickListener(v -> listener.onResortClick(resort));
    }
    
    private void updateFavoriteIcon(ImageView imageView, boolean isFavorite) {
        if (isFavorite) {
            imageView.setImageResource(android.R.drawable.star_big_on);
            imageView.setColorFilter(android.graphics.Color.parseColor("#FFD700")); // Gold color
        } else {
            imageView.setImageResource(android.R.drawable.btn_star_big_off);
            imageView.setColorFilter(null);
        }
    }

    @Override
    public int getItemCount() {
        return resorts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvFlag, tvTrackLength, tvLiftCount;
        ImageView ivFavorite;
        Button btnStopwatch;
        View cardView;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.resort_card);
            tvName = itemView.findViewById(R.id.tv_resort_name);
            tvFlag = itemView.findViewById(R.id.tv_flag);
            tvTrackLength = itemView.findViewById(R.id.tv_track_length);
            tvLiftCount = itemView.findViewById(R.id.tv_lift_count);
            ivFavorite = itemView.findViewById(R.id.iv_favorite);
            btnStopwatch = itemView.findViewById(R.id.btn_card_stopwatch);
        }
    }
}