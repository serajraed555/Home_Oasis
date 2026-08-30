package com.example.homeoasis.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.homeoasis.R;
import com.example.homeoasis.data.PlantData;
import com.example.homeoasis.model.Plant;
import com.example.homeoasis.ui.adapters.PlantAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlantGuideFragment extends Fragment {
    private RecyclerView recyclerView;
    private PlantAdapter plantAdapter;
    private List<Plant> allPlants;
    private List<Plant> filteredPlants;
    private SearchView searchView;
    private ChipGroup chipGroupSeason;

    public PlantGuideFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plant_guide, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        allPlants = PlantData.getAllPlants();
        filteredPlants = new ArrayList<>(allPlants);
        recyclerView = view.findViewById(R.id.recycler_view_plants);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        plantAdapter = new PlantAdapter(filteredPlants);
        recyclerView.setAdapter(plantAdapter);
        searchView = view.findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                filterPlants(newText, getSelectedSeason());
                return true;
            }
        });
        chipGroupSeason = view.findViewById(R.id.chip_group_season);
        chipGroupSeason.setOnCheckedStateChangeListener((chipGroup, checkedIds) -> filterPlants(searchView.getQuery().toString(), getSelectedSeason()));
        Chip chipAll = view.findViewById(R.id.chip_all);
        chipAll.setChecked(true);
    }

    private String getSelectedSeason() {
        int checkedChipId = chipGroupSeason.getCheckedChipId();
        if (checkedChipId == R.id.chip_summer) return "صيفي";
        else if (checkedChipId == R.id.chip_winter) return "شتوي";
        else if (checkedChipId == R.id.chip_spring) return "ربيعي";
        else return "الكل";
    }

    private void filterPlants(String query, String season) {
        filteredPlants.clear();
        for (Plant plant : allPlants) {
            boolean matchesQuery = query.isEmpty() || plant.getName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            boolean matchesSeason = season.equals("الكل") || plant.getSeason().equals(season);
            if (matchesQuery && matchesSeason) filteredPlants.add(plant);
        }
        plantAdapter.notifyDataSetChanged();
    }
}
