package com.example.skiapplicationfinal.data;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavoriteManager {
    private static final String PREF_NAME = "favorite_resorts";
    private static final String KEY_FAVORITES = "favorite_ids";
    
    private final SharedPreferences sharedPreferences;
    
    public FavoriteManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    public Set<String> getFavoriteIds() {
        return sharedPreferences.getStringSet(KEY_FAVORITES, new HashSet<>());
    }
    
    public boolean isFavorite(String resortId) {
        return getFavoriteIds().contains(resortId);
    }
    
    public void toggleFavorite(String resortId) {
        Set<String> favorites = new HashSet<>(getFavoriteIds());
        if (favorites.contains(resortId)) {
            favorites.remove(resortId);
        } else {
            favorites.add(resortId);
        }
        saveFavorites(favorites);
    }
    
    public void addFavorite(String resortId) {
        Set<String> favorites = new HashSet<>(getFavoriteIds());
        favorites.add(resortId);
        saveFavorites(favorites);
    }
    
    public void removeFavorite(String resortId) {
        Set<String> favorites = new HashSet<>(getFavoriteIds());
        favorites.remove(resortId);
        saveFavorites(favorites);
    }
    
    private void saveFavorites(Set<String> favorites) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putStringSet(KEY_FAVORITES, favorites);
        editor.apply();
    }
}


