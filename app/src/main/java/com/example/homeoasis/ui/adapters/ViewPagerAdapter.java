package com.example.homeoasis.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.homeoasis.R;
import java.util.List;

public class ViewPagerAdapter extends RecyclerView.Adapter<ViewPagerAdapter.Pager2ViewHolder> {

    private List<String> title;
    private List<String> details;
    private List<Integer> images;

    public ViewPagerAdapter(List<String> title, List<String> details, List<Integer> images) {
        this.title = title;
        this.details = details;
        this.images = images;
    }

    @NonNull
    @Override
    public Pager2ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Pager2ViewHolder(
                LayoutInflater.from(parent.getContext()).inflate(R.layout.item_page, parent, false)
        );
    }

    @Override
    public void onBindViewHolder(@NonNull Pager2ViewHolder holder, int position) {
        holder.itemTitle.setText(title.get(position));
        holder.itemDetails.setText(details.get(position));
        holder.itemImage.setImageResource(images.get(position));
    }

    @Override
    public int getItemCount() {
        return title.size();
    }

    static class Pager2ViewHolder extends RecyclerView.ViewHolder {
        TextView itemTitle;
        TextView itemDetails;
        ImageView itemImage;

        public Pager2ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemTitle = itemView.findViewById(R.id.tvTitle);
            itemDetails = itemView.findViewById(R.id.tvAbout);
            itemImage = itemView.findViewById(R.id.ivImage);
        }
    }
}
