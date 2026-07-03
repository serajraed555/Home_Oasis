package com.example.homeoasis;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PlantAdapter extends RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    private List<Plant> plantList;

    public PlantAdapter(List<Plant> plantList) {
        this.plantList = plantList;
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_plant_card, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        Plant plant = plantList.get(position);
        holder.tvPlantName.setText(plant.getName());
        holder.tvPlantSeason.setText(String.format(Locale.getDefault(), holder.itemView.getContext().getString(R.string.season_placeholder), plant.getSeason()));
        holder.tvHarvestPeriod.setText(String.format(Locale.getDefault(), holder.itemView.getContext().getString(R.string.harvest_period_placeholder), plant.getHarvestPeriod()));
        holder.tvWateringInfo.setText(String.format(Locale.getDefault(), holder.itemView.getContext().getString(R.string.watering_info_placeholder), plant.getWateringNeeds()));
        holder.tvSoilType.setText(String.format(Locale.getDefault(), holder.itemView.getContext().getString(R.string.soil_type_placeholder), plant.getSoilType()));
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    public static class PlantViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlantName;
        TextView tvPlantSeason;
        TextView tvHarvestPeriod;
        TextView tvWateringInfo;
        TextView tvSoilType;

        public PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlantName = itemView.findViewById(R.id.tv_plant_name);
            tvPlantSeason = itemView.findViewById(R.id.tv_plant_season);
            tvHarvestPeriod = itemView.findViewById(R.id.tv_harvest_period);
            tvWateringInfo = itemView.findViewById(R.id.tv_watering_info);
            tvSoilType = itemView.findViewById(R.id.tv_soil_type);
        }
    }
}
