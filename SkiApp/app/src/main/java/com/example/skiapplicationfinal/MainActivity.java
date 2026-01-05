package com.example.skiapplicationfinal;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.skiapplicationfinal.adapters.ResortAdapter;
import com.example.skiapplicationfinal.data.DataSource;
import com.example.skiapplicationfinal.data.FavoriteManager;
import com.example.skiapplicationfinal.data.SkiResort;
import com.example.skiapplicationfinal.stopwatch.StopwatchActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements ResortAdapter.OnResortClickListener, ResortAdapter.OnStopwatchButtonClickListener, ResortAdapter.OnFavoriteClickListener {

    private RecyclerView recyclerView;
    private ResortAdapter adapter;
    private List<SkiResort> allResorts;
    private List<SkiResort> filteredResorts;
    private FavoriteManager favoriteManager;
    private String searchQuery = "";
    private String selectedCountry = null;
    private Double minLength = null;
    private Integer minLifts = null;
    private SortType currentSortType = SortType.FAVORITES_FIRST;
    
    private enum SortType {
        FAVORITES_FIRST,
        NAME_ASC,
        NAME_DESC,
        LENGTH_ASC,
        LENGTH_DESC,
        LIFTS_ASC,
        LIFTS_DESC
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_main);

            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary));
            }

            favoriteManager = new FavoriteManager(this);
            allResorts = DataSource.getSkiResorts();
            filteredResorts = new ArrayList<>(allResorts);
            applyFiltersAndSort();

            recyclerView = findViewById(R.id.resort_recycler_view);
            if (recyclerView != null) {
                recyclerView.setLayoutManager(new LinearLayoutManager(this));
                adapter = new ResortAdapter(filteredResorts, this);
                recyclerView.setAdapter(adapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // If there's a crash, at least try to show something
            finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        
        if (searchView != null) {
            searchView.setQueryHint("Search resorts...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchQuery = query;
                    applyFiltersAndSort();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    searchQuery = newText;
                    applyFiltersAndSort();
                    return true;
                }
            });
        }
        
        return true;
    }
    
    private void applyFiltersAndSort() {
        filteredResorts.clear();
        
        // Apply search filter
        List<SkiResort> searchFiltered = new ArrayList<>();
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            searchFiltered.addAll(allResorts);
        } else {
            String lowerQuery = searchQuery.toLowerCase().trim();
            for (SkiResort resort : allResorts) {
                if (resort.getName().toLowerCase().contains(lowerQuery) ||
                    resort.getCountryFlagEmoji().toLowerCase().contains(lowerQuery)) {
                    searchFiltered.add(resort);
                }
            }
        }
        
        // Apply country filter
        if (selectedCountry != null && !selectedCountry.isEmpty()) {
            List<SkiResort> countryFiltered = new ArrayList<>();
            for (SkiResort resort : searchFiltered) {
                if (resort.getCountryFlagEmoji().equals(selectedCountry)) {
                    countryFiltered.add(resort);
                }
            }
            searchFiltered = countryFiltered;
        }
        
        // Apply length filter
        if (minLength != null) {
            List<SkiResort> lengthFiltered = new ArrayList<>();
            for (SkiResort resort : searchFiltered) {
                if (resort.getTotalLengthKm() >= minLength) {
                    lengthFiltered.add(resort);
                }
            }
            searchFiltered = lengthFiltered;
        }
        
        // Apply lifts filter
        if (minLifts != null) {
            List<SkiResort> liftsFiltered = new ArrayList<>();
            for (SkiResort resort : searchFiltered) {
                if (resort.getLiftCount() >= minLifts) {
                    liftsFiltered.add(resort);
                }
            }
            searchFiltered = liftsFiltered;
        }
        
        filteredResorts.addAll(searchFiltered);
        
        // Apply sorting
        sortResorts(filteredResorts, currentSortType);
        
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
    
    private void sortResorts(List<SkiResort> resorts, SortType sortType) {
        Collections.sort(resorts, (r1, r2) -> {
            switch (sortType) {
                case FAVORITES_FIRST:
                    boolean fav1 = favoriteManager.isFavorite(r1.getId());
                    boolean fav2 = favoriteManager.isFavorite(r2.getId());
                    if (fav1 && !fav2) return -1;
                    if (!fav1 && fav2) return 1;
                    return r1.getName().compareTo(r2.getName());
                    
                case NAME_ASC:
                    return r1.getName().compareTo(r2.getName());
                    
                case NAME_DESC:
                    return r2.getName().compareTo(r1.getName());
                    
                case LENGTH_ASC:
                    return Double.compare(r1.getTotalLengthKm(), r2.getTotalLengthKm());
                    
                case LENGTH_DESC:
                    return Double.compare(r2.getTotalLengthKm(), r1.getTotalLengthKm());
                    
                case LIFTS_ASC:
                    return Integer.compare(r1.getLiftCount(), r2.getLiftCount());
                    
                case LIFTS_DESC:
                    return Integer.compare(r2.getLiftCount(), r1.getLiftCount());
                    
                default:
                    return 0;
            }
        });
    }
    
    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.filter_title);
        
        // Get unique countries from resorts
        Set<String> countries = new HashSet<>();
        for (SkiResort resort : allResorts) {
            countries.add(resort.getCountryFlagEmoji());
        }
        List<String> countryList = new ArrayList<>(countries);
        Collections.sort(countryList);
        countryList.add(0, getString(R.string.filter_all));
        
        String[] countryArray = countryList.toArray(new String[0]);
        int selectedCountryIndex = 0;
        if (selectedCountry != null) {
            for (int i = 0; i < countryArray.length; i++) {
                if (countryArray[i].equals(selectedCountry)) {
                    selectedCountryIndex = i;
                    break;
                }
            }
        }
        
        android.widget.EditText lengthInput = new android.widget.EditText(this);
        lengthInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        lengthInput.setHint(getString(R.string.filter_min_length));
        if (minLength != null) {
            lengthInput.setText(String.valueOf(minLength));
        }
        
        android.widget.EditText liftsInput = new android.widget.EditText(this);
        liftsInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        liftsInput.setHint(getString(R.string.filter_min_lifts));
        if (minLifts != null) {
            liftsInput.setText(String.valueOf(minLifts));
        }
        
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        
        // Country spinner
        android.widget.Spinner countrySpinner = new android.widget.Spinner(this);
        android.widget.ArrayAdapter<String> countryAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, countryArray);
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countrySpinner.setAdapter(countryAdapter);
        countrySpinner.setSelection(selectedCountryIndex);
        
        layout.addView(new android.widget.TextView(this) {{
            setText(R.string.filter_by_country);
            setTextSize(16);
            setPadding(0, 0, 0, 10);
        }});
        layout.addView(countrySpinner);
        layout.addView(new android.widget.TextView(this) {{
            setText(R.string.filter_by_length);
            setTextSize(16);
            setPadding(0, 20, 0, 10);
        }});
        layout.addView(lengthInput);
        layout.addView(new android.widget.TextView(this) {{
            setText(R.string.filter_by_lifts);
            setTextSize(16);
            setPadding(0, 20, 0, 10);
        }});
        layout.addView(liftsInput);
        
        builder.setView(layout);
        
        builder.setPositiveButton(R.string.apply, (dialog, which) -> {
            String selected = countrySpinner.getSelectedItem().toString();
            if (selected.equals(getString(R.string.filter_all))) {
                selectedCountry = null;
            } else {
                selectedCountry = selected;
            }
            
            String lengthText = lengthInput.getText().toString().trim();
            try {
                minLength = lengthText.isEmpty() ? null : Double.parseDouble(lengthText);
            } catch (NumberFormatException e) {
                minLength = null;
            }
            
            String liftsText = liftsInput.getText().toString().trim();
            try {
                minLifts = liftsText.isEmpty() ? null : Integer.parseInt(liftsText);
            } catch (NumberFormatException e) {
                minLifts = null;
            }
            
            applyFiltersAndSort();
        });
        
        builder.setNegativeButton(R.string.cancel, null);
        builder.setNeutralButton(R.string.clear_filter, (dialog, which) -> {
            selectedCountry = null;
            minLength = null;
            minLifts = null;
            applyFiltersAndSort();
        });
        
        builder.show();
    }
    
    private void showSortDialog() {
        String[] sortOptions = {
            getString(R.string.sort_favorites_first),
            getString(R.string.sort_name_asc),
            getString(R.string.sort_name_desc),
            getString(R.string.sort_length_asc),
            getString(R.string.sort_length_desc),
            getString(R.string.sort_lifts_asc),
            getString(R.string.sort_lifts_desc)
        };
        
        SortType[] sortTypes = {
            SortType.FAVORITES_FIRST,
            SortType.NAME_ASC,
            SortType.NAME_DESC,
            SortType.LENGTH_ASC,
            SortType.LENGTH_DESC,
            SortType.LIFTS_ASC,
            SortType.LIFTS_DESC
        };
        
        int selectedIndex = 0;
        for (int i = 0; i < sortTypes.length; i++) {
            if (sortTypes[i] == currentSortType) {
                selectedIndex = i;
                break;
            }
        }
        
        new AlertDialog.Builder(this)
            .setTitle(R.string.sort_title)
            .setSingleChoiceItems(sortOptions, selectedIndex, (dialog, which) -> {
                currentSortType = sortTypes[which];
                applyFiltersAndSort();
                dialog.dismiss();
            })
            .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_stopwatch) {
            startActivity(new Intent(MainActivity.this, StopwatchActivity.class));
            return true;
        } else if (itemId == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (itemId == R.id.action_sort) {
            showSortDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onResortClick(SkiResort resort) {
        if (resort != null) {
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra("RESORT_ID", resort.getId());
            startActivity(intent);
        }
    }

    @Override
    public void onStopwatchButtonClick(SkiResort resort) {
        if (resort != null) {
            Intent intent = new Intent(MainActivity.this, StopwatchActivity.class);
            intent.putExtra("START_RESORT_ID", resort.getId());
            startActivity(intent);
        }
    }

    @Override
    public void onFavoriteClick(SkiResort resort, boolean isFavorite) {
        // Resort favorite status changed - re-apply filters and sort
        applyFiltersAndSort();
    }
}