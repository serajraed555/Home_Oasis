package com.example.homeoasis.ui.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.homeoasis.R;
import com.example.homeoasis.model.Plant;
import com.example.homeoasis.ui.activities.PlantDetailActivity;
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
        holder.tvWateringInfo.setText(String.format(Locale.getDefault(), holder.itemView.getContext().getString(R.string.watering_info_placeholder), plant.getWateringNeeds()));
        holder.imgPlant.setImageResource(plant.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), PlantDetailActivity.class);
            intent.putExtra("name", plant.getName());
            intent.putExtra("category", plant.getSubCategory());
            intent.putExtra("watering", plant.getWateringNeeds());
            intent.putExtra("sun", plant.getSunNeeds());
            intent.putExtra("season", plant.getSeason());
            intent.putExtra("soil", plant.getSoilType());
            intent.putExtra("description", plant.getDescription());
            intent.putExtra("plantingMethod", plant.getPlantingMethod());
            intent.putExtra("imageResId", plant.getImageResId());
            intent.putExtra("startMonth", plant.getStartMonth());
            intent.putExtra("endMonth", plant.getEndMonth());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    public static class PlantViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlantName;
        TextView tvPlantSeason;
        TextView tvWateringInfo;
        ImageView imgPlant;

        public PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlantName = itemView.findViewById(R.id.tv_plant_name);
            tvPlantSeason = itemView.findViewById(R.id.tv_plant_season);
            tvWateringInfo = itemView.findViewById(R.id.tv_watering_info);
            imgPlant = itemView.findViewById(R.id.iv_plant_card);
        }
    }
}
