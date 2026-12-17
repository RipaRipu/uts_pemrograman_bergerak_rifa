package com.nijo.padanguts.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.DashboardActivity;
import com.nijo.padanguts.R;
import com.nijo.padanguts.adapter.CartAdapter;
import com.nijo.padanguts.adapter.OrderHistoryAdapter;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.OrderRecord;

import java.util.List;

public class PesananFragment extends Fragment {

    private static final String ARG_FULLNAME = "arg_fullname";
    private static final String ARG_USERNAME = "arg_username";
    private static final String ARG_STATUS = "arg_status";

    private String fullName;
    private String username;
    private boolean isAdmin;

    private CardView cardEmptyCart;
    private LinearLayout layoutCartContent, layoutPromoDiscount;
    private TextView tvCartSubtotal, tvPromoAppliedName, tvCartDiscount, tvCartTotal, tvEmptyHistory;
    private CartAdapter cartAdapter;
    private OrderHistoryAdapter historyAdapter;

    public static PesananFragment newInstance(String fullName, String username, String status) {
        PesananFragment f = new PesananFragment();
        Bundle b = new Bundle();
        b.putString(ARG_FULLNAME, fullName);
        b.putString(ARG_USERNAME, username);
        b.putString(ARG_STATUS, status);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pesanan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fullName = getArguments() != null ? getArguments().getString(ARG_FULLNAME, "Pelanggan") : "Pelanggan";
        username = getArguments() != null ? getArguments().getString(ARG_USERNAME, "user") : "user";
        String status = getArguments() != null ? getArguments().getString(ARG_STATUS, "User") : "User";
        isAdmin = status.equalsIgnoreCase("Admin");

        cardEmptyCart = view.findViewById(R.id.cardEmptyCart);
        layoutCartContent = view.findViewById(R.id.layoutCartContent);
        layoutPromoDiscount = view.findViewById(R.id.layoutPromoDiscount);
        tvCartSubtotal = view.findViewById(R.id.tvCartSubtotal);
        tvPromoAppliedName = view.findViewById(R.id.tvPromoAppliedName);
        tvCartDiscount = view.findViewById(R.id.tvCartDiscount);
        tvCartTotal = view.findViewById(R.id.tvCartTotal);
        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory);

        view.findViewById(R.id.btnGoToDish).setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).navigateToTab(R.id.nav_hidangan);
            }
        });

        Spinner spService = view.findViewById(R.id.spServiceType);
        String[] services = {"Makan di Tempat (Hidang)", "Bungkus (Nasi Rames)", "Pesan Antar"};
        spService.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, services));

        RecyclerView rvCart = view.findViewById(R.id.rvCart);
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new CartAdapter(PadangRepository.getInstance().getCartList(), (item, delta) -> {
            PadangRepository.getInstance().updateCartQuantity(item, delta);
            refreshUI();
        });
        rvCart.setAdapter(cartAdapter);

        RecyclerView rvHistory = view.findViewById(R.id.rvOrderHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        historyAdapter = new OrderHistoryAdapter(
                PadangRepository.getInstance().getOrderHistoryForUser(username, isAdmin),
                isAdmin,
                record -> {
                    record.setStatus("Selesai");
                    refreshUI();
                    Toast.makeText(requireContext(), "Pesanan " + record.getOrderCode() + " diselesaikan", Toast.LENGTH_SHORT).show();
                }
        );
        rvHistory.setAdapter(historyAdapter);

        MaterialButton btnCheckout = view.findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            OrderRecord created = PadangRepository.getInstance().checkout(username, fullName, spService.getSelectedItem().toString());
            if (created != null) {
                Toast.makeText(requireContext(), "Pesanan " + created.getOrderCode() + " berhasil dibuat!", Toast.LENGTH_SHORT).show();
                refreshUI();
            }
        });

        refreshUI();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUI();
    }

    private void refreshUI() {
        boolean isEmpty = PadangRepository.getInstance().getCartList().isEmpty();
        cardEmptyCart.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        layoutCartContent.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        int subtotal = PadangRepository.getInstance().getCartSubtotal();
        PadangRepository.PromoDiscountResult disc = PadangRepository.getInstance().calculateBestDiscount();

        tvCartSubtotal.setText(PadangRepository.formatRupiah(subtotal));
        if (disc.discountAmount > 0) {
            layoutPromoDiscount.setVisibility(View.VISIBLE);
            tvPromoAppliedName.setText(disc.promoTitle);
            tvCartDiscount.setText("-" + PadangRepository.formatRupiah(disc.discountAmount));
        } else {
            layoutPromoDiscount.setVisibility(View.GONE);
        }
        tvCartTotal.setText(PadangRepository.formatRupiah(Math.max(0, subtotal - disc.discountAmount)));

        if (cartAdapter != null) cartAdapter.notifyDataSetChanged();
        List<OrderRecord> visible = PadangRepository.getInstance().getOrderHistoryForUser(username, isAdmin);
        tvEmptyHistory.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        if (historyAdapter != null) historyAdapter.updateOrders(visible);
    }
}
