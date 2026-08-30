package com.example.homeoasis.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.homeoasis.R;
import com.example.homeoasis.data.AppDatabase;
import com.example.homeoasis.model.MyPlant;
import com.example.homeoasis.utils.ReminderHelper;
import java.util.List;
import java.util.Locale;

public class MyGardenAdapter extends RecyclerView.Adapter<MyGardenAdapter.ViewHolder> {
    private List<MyPlant> plants;

    public MyGardenAdapter(List<MyPlant> plants) {
        this.plants = plants;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_my_plant_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MyPlant plant = plants.get(position);
        holder.tvName.setText(plant.getName());
        holder.imgPlant.setImageResource(plant.getImageResId());
        
        long diff = plant.getNextWateringTime() - System.currentTimeMillis();
        String countdown;
        if (diff > 0) {
            long hours = diff / (1000 * 60 * 60);
            long minutes = (diff / (1000 * 60)) % 60;
            if (hours > 24) {
                countdown = holder.itemView.getContext().getString(R.string.in_days, hours / 24);
            } else {
                countdown = holder.itemView.getContext().getString(R.string.in_hours_minutes, hours, minutes);
            }
        } else {
            countdown = holder.itemView.getContext().getString(R.string.watering_late);
        }
        holder.tvNextWatering.setText(holder.itemView.getContext().getString(R.string.next_watering_label, countdown));
        
        int health = plant.getHealthPercentage();
        holder.tvStatus.setText(holder.itemView.getContext().getString(R.string.plant_pulse, health));
        
        if (health >= 90) {
            holder.tvVoice.setText(holder.itemView.getContext().getString(R.string.voice_fresh));
        } else if (health >= 70) {
            holder.tvVoice.setText(holder.itemView.getContext().getString(R.string.voice_good));
        } else if (health >= 40) {
            holder.tvVoice.setText(holder.itemView.getContext().getString(R.string.voice_thirsty));
        } else {
            holder.tvVoice.setText(holder.itemView.getContext().getString(R.string.voice_danger));
        }

        if (health < 50) {
            holder.tvStatus.setTextColor(android.graphics.Color.RED);
        } else {
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#2D5A27"));
        }

        holder.btnWater.setOnClickListener(v -> {
            v.setEnabled(false);
            plant.setLastWatered(System.currentTimeMillis());
            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
                db.plantDao().update(plant);
                ReminderHelper.scheduleWateringReminder(holder.itemView.getContext(), plant);
                if (holder.itemView.getContext() instanceof android.app.Activity) {
                    ((android.app.Activity) holder.itemView.getContext()).runOnUiThread(() -> {
                        notifyItemChanged(position);
                        v.setEnabled(true);
                        android.widget.Toast.makeText(holder.itemView.getContext(), holder.itemView.getContext().getString(R.string.watered_thanks), android.widget.Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();
        });

        holder.btnDelete.setOnClickListener(v -> {
            v.setEnabled(false);
            new androidx.appcompat.app.AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle(holder.itemView.getContext().getString(R.string.delete_plant))
                    .setMessage(holder.itemView.getContext().getString(R.string.delete_confirm_msg, plant.getName()))
                    .setPositiveButton(holder.itemView.getContext().getString(R.string.delete_btn), (dialog, which) -> {
                        new Thread(() -> {
                            AppDatabase db = AppDatabase.getInstance(holder.itemView.getContext());
                            db.plantDao().delete(plant);
                            if (holder.itemView.getContext() instanceof android.app.Activity) {
                                ((android.app.Activity) holder.itemView.getContext()).runOnUiThread(() -> {
                                    int currentPos = holder.getBindingAdapterPosition();
                                    if (currentPos != RecyclerView.NO_POSITION) {
                                        plants.remove(currentPos);
                                        notifyItemRemoved(currentPos);
                                        notifyItemRangeChanged(currentPos, plants.size());
                                    }
                                });
                            }
                        }).start();
                    })
                    .setNegativeButton(holder.itemView.getContext().getString(R.string.cancel_btn), (dialog, which) -> v.setEnabled(true))
                    .setOnCancelListener(dialog -> v.setEnabled(true))
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return plants.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvNextWatering, tvStatus, tvVoice;
        ImageView imgPlant;
        View btnWater, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_my_plant_name);
            tvNextWatering = itemView.findViewById(R.id.tv_next_watering);
            tvStatus = itemView.findViewById(R.id.tv_plant_status);
            tvVoice = itemView.findViewById(R.id.tv_plant_voice);
            imgPlant = itemView.findViewById(R.id.iv_my_plant_image);
            btnWater = itemView.findViewById(R.id.btn_water_now);
            btnDelete = itemView.findViewById(R.id.btn_delete_plant);
        }
    }
}
