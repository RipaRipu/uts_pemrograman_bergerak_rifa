package com.nijo.padanguts.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.DashboardActivity;
import com.nijo.padanguts.R;
import com.nijo.padanguts.adapter.DishGridAdapter;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.DishItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment 2: Hidangan RM Padang Ni Jo dalam layout Grid 2 Kolom.
 */
public class HidanganFragment extends Fragment {

    private static final String ARG_FULLNAME = "arg_fullname";
    private static final String ARG_STATUS = "arg_status";

    private String currentCat = "Semua";
    private DishGridAdapter adapter;
    private CardView cardBanner;
    private TextView tvBannerInfo;
    private MaterialButton btnAll, btnLauk, btnSayur, btnMinuman;

    public static HidanganFragment newInstance(String fullName, String status) {
        HidanganFragment f = new HidanganFragment();
        Bundle b = new Bundle();
        b.putString(ARG_FULLNAME, fullName);
        b.putString(ARG_STATUS, status);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hidangan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String status = getArguments() != null ? getArguments().getString(ARG_STATUS, "User") : "User";
        boolean isAdmin = status.equalsIgnoreCase("Admin");

        MaterialButton btnAddDish = view.findViewById(R.id.btnAdminAddDish);
        btnAddDish.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        btnAddDish.setOnClickListener(v -> showAddDishDialog());

        cardBanner = view.findViewById(R.id.cardDishCartBanner);
        tvBannerInfo = view.findViewById(R.id.tvDishCartBannerInfo);
        cardBanner.setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).navigateToTab(R.id.nav_pesanan);
            }
        });

        btnAll = view.findViewById(R.id.btnCatAll);
        btnLauk = view.findViewById(R.id.btnCatLauk);
        btnSayur = view.findViewById(R.id.btnCatSayur);
        btnMinuman = view.findViewById(R.id.btnCatMinuman);

        btnAll.setOnClickListener(v -> applyFilter("Semua"));
        btnLauk.setOnClickListener(v -> applyFilter("Lauk Utama"));
        btnSayur.setOnClickListener(v -> applyFilter("Sayur & Sambal"));
        btnMinuman.setOnClickListener(v -> applyFilter("Minuman"));

        RecyclerView rv = view.findViewById(R.id.rvDishes);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        adapter = new DishGridAdapter(getFilteredList(), isAdmin, new DishGridAdapter.OnDishActionListener() {
            @Override
            public void onAddToCart(DishItem item) {
                PadangRepository.getInstance().addToCart(item);
                Toast.makeText(requireContext(), item.getName() + " masuk keranjang", Toast.LENGTH_SHORT).show();
                updateBanner();
            }

            @Override
            public void onImageClick(DishItem item) {
                showImagePreviewDialog(item);
            }

            @Override
            public void onEditDish(DishItem item) {
                showEditDishDialog(item);
            }

            @Override
            public void onToggleStock(DishItem item) {
                item.setAvailable(!item.isAvailable());
                adapter.updateItems(getFilteredList());
            }
        });
        rv.setAdapter(adapter);

        updateFilterButtons();
        updateBanner();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateBanner();
    }

    private void applyFilter(String cat) {
        currentCat = cat;
        updateFilterButtons();
        adapter.updateItems(getFilteredList());
    }

    private List<DishItem> getFilteredList() {
        List<DishItem> all = PadangRepository.getInstance().getDishList();
        if (currentCat.equals("Semua")) return new ArrayList<>(all);
        List<DishItem> out = new ArrayList<>();
        for (DishItem d : all) {
            if (d.getCategory().equals(currentCat)) out.add(d);
        }
        return out;
    }

    private void updateFilterButtons() {
        styleBtn(btnAll, currentCat.equals("Semua"));
        styleBtn(btnLauk, currentCat.equals("Lauk Utama"));
        styleBtn(btnSayur, currentCat.equals("Sayur & Sambal"));
        styleBtn(btnMinuman, currentCat.equals("Minuman"));
    }

    private void styleBtn(MaterialButton btn, boolean active) {
        int maroon = ContextCompat.getColor(requireContext(), R.color.maroon_primary);
        int white = ContextCompat.getColor(requireContext(), R.color.white);
        btn.setBackgroundColor(active ? maroon : white);
        btn.setTextColor(active ? white : maroon);
    }

    private void updateBanner() {
        int count = PadangRepository.getInstance().getCartItemCount();
        if (count > 0) {
            cardBanner.setVisibility(View.VISIBLE);
            tvBannerInfo.setText(count + " hidangan • " +
                    PadangRepository.formatRupiah(PadangRepository.getInstance().getCartTotalAfterDiscount()));
        } else {
            cardBanner.setVisibility(View.GONE);
        }
    }

    private void showImagePreviewDialog(DishItem item) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        ImageView iv = new ImageView(requireContext());
        int sz = (int) (240 * getResources().getDisplayMetrics().density);
        iv.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setImageResource(item.getImageResId());
        layout.addView(iv);

        TextView tvP = new TextView(requireContext());
        tvP.setText(item.getCategory() + " • " + PadangRepository.formatRupiah(item.getPrice()));
        tvP.setTextColor(ContextCompat.getColor(requireContext(), R.color.maroon_primary));
        tvP.setTextSize(14f);
        tvP.setPadding(0, 12, 0, 6);
        layout.addView(tvP);

        TextView tvD = new TextView(requireContext());
        tvD.setText(item.getDescription());
        tvD.setGravity(Gravity.CENTER);
        tvD.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted));
        tvD.setTextSize(13f);
        layout.addView(tvD);

        new AlertDialog.Builder(requireContext())
                .setTitle(item.getName())
                .setView(layout)
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void showAddDishDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext());
        etName.setHint("Nama Hidangan");
        layout.addView(etName);

        Spinner spCat = new Spinner(requireContext());
        String[] cats = {"Lauk Utama", "Sayur & Sambal", "Minuman"};
        spCat.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cats));
        layout.addView(spCat);

        EditText etPrice = new EditText(requireContext());
        etPrice.setHint("Harga (Rp)");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPrice);

        EditText etDesc = new EditText(requireContext());
        etDesc.setHint("Deskripsi hidangan");
        layout.addView(etDesc);

        new AlertDialog.Builder(requireContext())
                .setTitle("Tambah Hidangan Baru")
                .setView(layout)
                .setPositiveButton("Simpan", (d, w) -> {
                    String n = etName.getText().toString().trim();
                    String p = etPrice.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (n.isEmpty() || p.isEmpty()) {
                        Toast.makeText(requireContext(), "Nama dan harga wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PadangRepository.getInstance().addDish(n, spCat.getSelectedItem().toString(),
                            desc.isEmpty() ? "Hidangan khas RM Padang Ni Jo" : desc, Integer.parseInt(p));
                    adapter.updateItems(getFilteredList());
                    Toast.makeText(requireContext(), "Hidangan ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showEditDishDialog(DishItem item) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etName = new EditText(requireContext());
        etName.setText(item.getName());
        layout.addView(etName);

        Spinner spCat = new Spinner(requireContext());
        String[] cats = {"Lauk Utama", "Sayur & Sambal", "Minuman"};
        spCat.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cats));
        for (int i = 0; i < cats.length; i++) {
            if (cats[i].equals(item.getCategory())) {
                spCat.setSelection(i);
                break;
            }
        }
        layout.addView(spCat);

        EditText etPrice = new EditText(requireContext());
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPrice.setText(String.valueOf(item.getPrice()));
        layout.addView(etPrice);

        EditText etDesc = new EditText(requireContext());
        etDesc.setText(item.getDescription());
        layout.addView(etDesc);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Hidangan")
                .setView(layout)
                .setPositiveButton("Simpan", (d, w) -> {
                    String n = etName.getText().toString().trim();
                    String p = etPrice.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (n.isEmpty() || p.isEmpty()) {
                        Toast.makeText(requireContext(), "Nama dan harga wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    item.setName(n);
                    item.setCategory(spCat.getSelectedItem().toString());
                    item.setPrice(Integer.parseInt(p));
                    item.setDescription(desc.isEmpty() ? item.getDescription() : desc);
                    adapter.updateItems(getFilteredList());
                    updateBanner();
                    Toast.makeText(requireContext(), "Hidangan diperbarui!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
