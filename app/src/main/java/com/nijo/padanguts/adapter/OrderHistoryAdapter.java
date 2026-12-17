package com.nijo.padanguts.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.R;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.OrderRecord;

import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderVH> {

    public interface OnOrderActionListener {
        void onComplete(OrderRecord record);
    }

    private List<OrderRecord> orders;
    private final boolean isAdmin;
    private final OnOrderActionListener listener;

    public OrderHistoryAdapter(List<OrderRecord> orders, boolean isAdmin, OnOrderActionListener listener) {
        this.orders = orders;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void updateOrders(List<OrderRecord> next) {
        this.orders = next;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderVH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_history, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OrderVH h, int pos) {
        OrderRecord r = orders.get(pos);
        h.tvCode.setText(r.getOrderCode() + " • " + r.getServiceType());
        h.tvCustomer.setText("Pemesan: " + r.getCustomerName());
        h.tvSummary.setText(r.getSummary());

        String totalStr = "Total: " + PadangRepository.formatRupiah(r.getTotalAmount());
        if (r.getDiscountAmount() > 0) {
            totalStr += " (Hemat " + PadangRepository.formatRupiah(r.getDiscountAmount()) + ")";
        }
        h.tvTotal.setText(totalStr);
        h.tvStatus.setText(r.getStatus());

        boolean done = r.getStatus().equalsIgnoreCase("Selesai");
        if (done) {
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_done);
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.promo_green_text));
            h.btnComplete.setVisibility(View.GONE);
        } else {
            h.tvStatus.setBackgroundResource(R.drawable.bg_badge_process);
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.status_process_text));
            h.btnComplete.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        }
        h.btnComplete.setOnClickListener(v -> listener.onComplete(r));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderVH extends RecyclerView.ViewHolder {
        TextView tvCode, tvStatus, tvCustomer, tvSummary, tvTotal;
        MaterialButton btnComplete;

        OrderVH(@NonNull View v) {
            super(v);
            tvCode = v.findViewById(R.id.tvOrderCode);
            tvStatus = v.findViewById(R.id.tvOrderStatus);
            tvCustomer = v.findViewById(R.id.tvOrderCustomer);
            tvSummary = v.findViewById(R.id.tvOrderSummary);
            tvTotal = v.findViewById(R.id.tvOrderTotal);
            btnComplete = v.findViewById(R.id.btnCompleteOrder);
        }
    }
}
