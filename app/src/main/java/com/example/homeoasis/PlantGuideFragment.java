package com.example.homeoasis;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.SearchView;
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

    public PlantGuideFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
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
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterPlants(newText, getSelectedSeason());
                return true;
            }
        });

        chipGroupSeason = view.findViewById(R.id.chip_group_season);
        chipGroupSeason.setOnCheckedStateChangeListener(new ChipGroup.OnCheckedStateChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull ChipGroup chipGroup, @NonNull List<Integer> checkedIds) {
                filterPlants(searchView.getQuery().toString(), getSelectedSeason());
            }
        });

        // Set default selected chip to "All"
        Chip chipAll = view.findViewById(R.id.chip_all);
        chipAll.setChecked(true);
    }

    private String getSelectedSeason() {
        int checkedChipId = chipGroupSeason.getCheckedChipId();
        if (checkedChipId == R.id.chip_summer) {
            return "صيفي";
        } else if (checkedChipId == R.id.chip_winter) {
            return "شتوي";
        } else if (checkedChipId == R.id.chip_spring) {
            return "ربيعي";
        } else {
            return "الكل";
        }
    }

    private void filterPlants(String query, String season) {
        filteredPlants.clear();
        for (Plant plant : allPlants) {
            boolean matchesQuery = query.isEmpty() ||
                    plant.getName().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            boolean matchesSeason = season.equals("الكل") ||
                    plant.getSeason().equals(season);

            if (matchesQuery && matchesSeason) {
                filteredPlants.add(plant);
            }
        }
        plantAdapter.notifyDataSetChanged();
    }
}
