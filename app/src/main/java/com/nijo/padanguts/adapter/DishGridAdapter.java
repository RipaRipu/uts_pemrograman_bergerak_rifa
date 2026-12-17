package com.nijo.padanguts.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.R;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.DishItem;

import java.util.List;

/**
 * Adapter Grid 2 Kolom untuk menampilkan hidangan RM Padang Ni Jo.
 */
public class DishGridAdapter extends RecyclerView.Adapter<DishGridAdapter.DishViewHolder> {

    public interface OnDishActionListener {
        void onAddToCart(DishItem item);
        void onImageClick(DishItem item);
        void onEditDish(DishItem item);
        void onToggleStock(DishItem item);
    }

    private List<DishItem> items;
    private final boolean isAdmin;
    private final OnDishActionListener listener;

    public DishGridAdapter(List<DishItem> items, boolean isAdmin, OnDishActionListener listener) {
        this.items = items;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void updateItems(List<DishItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DishViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dish_grid, parent, false);
        return new DishViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DishViewHolder holder, int position) {
        DishItem item = items.get(position);
        holder.tvCategory.setText(item.getCategory());
        holder.tvName.setText(item.getName());
        holder.tvPrice.setText(PadangRepository.formatRupiah(item.getPrice()));
        holder.ivImage.setImageResource(item.getImageResId());

        holder.ivImage.setOnClickListener(v -> listener.onImageClick(item));

        holder.btnAdd.setEnabled(item.isAvailable());
        holder.btnAdd.setText(item.isAvailable() ? "+ Tambah" : "Habis");
        holder.btnAdd.setAlpha(item.isAvailable() ? 1.0f : 0.5f);
        holder.btnAdd.setOnClickListener(v -> listener.onAddToCart(item));

        if (isAdmin) {
            holder.layoutAdmin.setVisibility(View.VISIBLE);
            holder.tvEdit.setOnClickListener(v -> listener.onEditDish(item));
            holder.tvStock.setText(item.isAvailable() ? "Tersedia" : "Habis");
            holder.tvStock.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(),
                    item.isAvailable() ? R.color.promo_green_text : R.color.danger_red
            ));
            holder.tvStock.setOnClickListener(v -> listener.onToggleStock(item));
        } else {
            holder.layoutAdmin.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DishViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvCategory, tvName, tvPrice, tvEdit, tvStock;
        MaterialButton btnAdd;
        LinearLayout layoutAdmin;

        DishViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivDishImage);
            tvCategory = itemView.findViewById(R.id.tvDishCategory);
            tvName = itemView.findViewById(R.id.tvDishName);
            tvPrice = itemView.findViewById(R.id.tvDishPrice);
            btnAdd = itemView.findViewById(R.id.btnAddDish);
            layoutAdmin = itemView.findViewById(R.id.layoutAdminDishActions);
            tvEdit = itemView.findViewById(R.id.tvDishEdit);
            tvStock = itemView.findViewById(R.id.tvDishStock);
        }
    }
}
