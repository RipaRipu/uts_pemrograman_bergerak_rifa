package com.nijo.padanguts.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nijo.padanguts.DashboardActivity;
import com.nijo.padanguts.R;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.model.DishItem;
import com.nijo.padanguts.model.OrderRecord;
import com.nijo.padanguts.model.PromoItem;

import java.util.ArrayList;
import java.util.List;

public class BerandaFragment extends Fragment {

    private static final String ARG_FULLNAME = "arg_fullname";
    private static final String ARG_USERNAME = "arg_username";
    private static final String ARG_STATUS = "arg_status";

    private TextView tvPromoHighlight;

    public static BerandaFragment newInstance(String fullName, String username, String status) {
        BerandaFragment f = new BerandaFragment();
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
        return inflater.inflate(R.layout.fragment_beranda, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String fullName = getArguments() != null ? getArguments().getString(ARG_FULLNAME, "Pelanggan") : "Pelanggan";
        String username = getArguments() != null ? getArguments().getString(ARG_USERNAME, "user") : "user";
        String status = getArguments() != null ? getArguments().getString(ARG_STATUS, "User") : "User";
        boolean isAdmin = status.equalsIgnoreCase("Admin");

        TextView tvFullName = view.findViewById(R.id.tvBerandaFullName);
        TextView tvMeta = view.findViewById(R.id.tvBerandaMeta);
        tvPromoHighlight = view.findViewById(R.id.tvPromoHighlight);
        LinearLayout layoutAdminSection = view.findViewById(R.id.layoutAdminSection);

        tvFullName.setText(fullName);
        tvMeta.setText("@" + username + " • Status: " + status);
        layoutAdminSection.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        updatePromoHighlight();

        view.findViewById(R.id.cardActionHidangan).setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).navigateToTab(R.id.nav_hidangan);
            }
        });

        view.findViewById(R.id.cardActionPesanan).setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).navigateToTab(R.id.nav_pesanan);
            }
        });

        view.findViewById(R.id.cardPromoBanner).setOnClickListener(v -> showActivePromosDialog());

        if (isAdmin) {
            view.findViewById(R.id.cardAdminManageDish).setOnClickListener(v -> {
                if (getActivity() instanceof DashboardActivity) {
                    ((DashboardActivity) getActivity()).navigateToTab(R.id.nav_hidangan);
                }
            });

            view.findViewById(R.id.cardAdminManagePromo).setOnClickListener(v -> showManagePromoDialog());

            view.findViewById(R.id.cardAdminReport).setOnClickListener(v -> {
                int count = PadangRepository.getInstance().getOrderHistory().size();
                int omzet = 0;
                for (OrderRecord r : PadangRepository.getInstance().getOrderHistory()) {
                    omzet += r.getTotalAmount();
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle("Laporan Penjualan RM Ni Jo")
                        .setMessage("Total Pesanan: " + count + " transaksi\nTotal Pendapatan: " + PadangRepository.formatRupiah(omzet))
                        .setPositiveButton("OK", null)
                        .show();
            });
        }
    }

    private void updatePromoHighlight() {
        List<PromoItem> promos = PadangRepository.getInstance().getPromoList();
        int active = 0;
        String first = null;
        for (PromoItem p : promos) {
            if (p.isActive()) {
                active++;
                if (first == null) first = p.getTitle();
            }
        }
        tvPromoHighlight.setText(active > 0 ? active + " promo aktif • " + first : "Belum ada promo aktif");
    }

    private void showActivePromosDialog() {
        StringBuilder sb = new StringBuilder();
        for (PromoItem p : PadangRepository.getInstance().getPromoList()) {
            if (p.isActive()) {
                sb.append("• ").append(p.getTitle())
                        .append("\n  Periode: ").append(p.getValidPeriod()).append("\n\n");
            }
        }
        if (sb.length() == 0) sb.append("Saat ini belum ada promo aktif.");
        else sb.append("Diskon diterapkan otomatis di halaman Pesanan!");

        new AlertDialog.Builder(requireContext())
                .setTitle("Promo RM Padang Ni Jo")
                .setMessage(sb.toString())
                .setPositiveButton("Tutup", null)
                .show();
    }

    private void showManagePromoDialog() {
        List<PromoItem> promos = PadangRepository.getInstance().getPromoList();
        String[] labels = new String[promos.size()];
        boolean[] checked = new boolean[promos.size()];
        for (int i = 0; i < promos.size(); i++) {
            labels[i] = promos.get(i).getTitle() + " (" + promos.get(i).getValidPeriod() + ")";
            checked[i] = promos.get(i).isActive();
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Kelola Promo (Centang = Aktif)")
                .setMultiChoiceItems(labels, checked, (d, which, isChecked) -> {
                    promos.get(which).setActive(isChecked);
                    updatePromoHighlight();
                })
                .setPositiveButton("Selesai", (d, w) -> updatePromoHighlight())
                .setNeutralButton("+ Tambah Promo", (d, w) -> showAddPromoTypeDialog())
                .show();
    }

    private void showAddPromoTypeDialog() {
        String[] types = {"Promo Paket Combo (2 Hidangan)", "Promo Diskon Minimal Belanja / Tanggal"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Pilih Jenis Promo")
                .setItems(types, (d, w) -> {
                    if (w == 0) showAddComboPromoDialog();
                    else showAddMinSpendPromoDialog();
                }).show();
    }

    private void showAddComboPromoDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(requireContext());
        etTitle.setHint("Judul Promo");
        layout.addView(etTitle);

        EditText etPct = new EditText(requireContext());
        etPct.setHint("Diskon %");
        etPct.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPct);

        List<DishItem> dishes = PadangRepository.getInstance().getDishList();
        List<String> names = new ArrayList<>();
        for (DishItem d : dishes) names.add(d.getName());

        Spinner sp1 = new Spinner(requireContext());
        sp1.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
        layout.addView(sp1);

        Spinner sp2 = new Spinner(requireContext());
        sp2.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
        layout.addView(sp2);

        EditText etPeriod = new EditText(requireContext());
        etPeriod.setHint("Periode / Tanggal");
        layout.addView(etPeriod);

        new AlertDialog.Builder(requireContext())
                .setTitle("Tambah Promo Paket")
                .setView(layout)
                .setPositiveButton("Simpan", (d, w) -> {
                    String t = etTitle.getText().toString().trim();
                    String p = etPct.getText().toString().trim();
                    String pr = etPeriod.getText().toString().trim();
                    if (t.isEmpty() || p.isEmpty()) {
                        Toast.makeText(requireContext(), "Judul dan diskon wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PadangRepository.getInstance().addComboPromo(
                            t, Integer.parseInt(p),
                            dishes.get(sp1.getSelectedItemPosition()).getId(),
                            dishes.get(sp2.getSelectedItemPosition()).getId(),
                            pr.isEmpty() ? "Berlaku Setiap Hari" : pr);
                    updatePromoHighlight();
                    Toast.makeText(requireContext(), "Promo ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showAddMinSpendPromoDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        EditText etTitle = new EditText(requireContext());
        etTitle.setHint("Judul Promo");
        layout.addView(etTitle);

        EditText etPct = new EditText(requireContext());
        etPct.setHint("Diskon %");
        etPct.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPct);

        EditText etMin = new EditText(requireContext());
        etMin.setHint("Minimal Belanja (Rp)");
        etMin.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(etMin);

        EditText etPeriod = new EditText(requireContext());
        etPeriod.setHint("Tanggal Berlaku");
        layout.addView(etPeriod);

        new AlertDialog.Builder(requireContext())
                .setTitle("Tambah Promo Minimal Belanja")
                .setView(layout)
                .setPositiveButton("Simpan", (d, w) -> {
                    String t = etTitle.getText().toString().trim();
                    String p = etPct.getText().toString().trim();
                    String m = etMin.getText().toString().trim();
                    String pr = etPeriod.getText().toString().trim();
                    if (t.isEmpty() || p.isEmpty() || m.isEmpty()) {
                        Toast.makeText(requireContext(), "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PadangRepository.getInstance().addMinSpendPromo(
                            t, Integer.parseInt(p), Integer.parseInt(m),
                            pr.isEmpty() ? "Berlaku Setiap Hari" : pr);
                    updatePromoHighlight();
                    Toast.makeText(requireContext(), "Promo ditambahkan!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
