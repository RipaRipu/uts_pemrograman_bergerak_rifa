package com.nijo.padanguts.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.R;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.CartItem;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {

    public interface OnCartChangeListener {
        void onQtyChange(CartItem item, int delta);
    }

    private final List<CartItem> items;
    private final OnCartChangeListener listener;

    public CartAdapter(List<CartItem> items, OnCartChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CartVH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CartVH h, int pos) {
        CartItem item = items.get(pos);
        h.tvName.setText(item.getDishItem().getName());
        h.tvSubtotal.setText(PadangRepository.formatRupiah(item.getSubtotal()));
        h.tvQty.setText(String.valueOf(item.getQuantity()));
        h.btnMinus.setOnClickListener(v -> listener.onQtyChange(item, -1));
        h.btnPlus.setOnClickListener(v -> listener.onQtyChange(item, 1));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CartVH extends RecyclerView.ViewHolder {
        TextView tvName, tvSubtotal, tvQty;
        MaterialButton btnMinus, btnPlus;

        CartVH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvCartItemName);
            tvSubtotal = v.findViewById(R.id.tvCartItemSubtotal);
            tvQty = v.findViewById(R.id.tvCartQty);
            btnMinus = v.findViewById(R.id.btnCartMinus);
            btnPlus = v.findViewById(R.id.btnCartPlus);
        }
    }
}
