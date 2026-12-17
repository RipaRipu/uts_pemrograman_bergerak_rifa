package com.nijo.padanguts;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.nijo.padanguts.data.PadangRepository;
import com.nijo.padanguts.fragment.BerandaFragment;
import com.nijo.padanguts.fragment.HidanganFragment;
import com.nijo.padanguts.fragment.PesananFragment;

public class DashboardActivity extends AppCompatActivity {

    private String fullName;
    private String username;
    private String status;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        fullName = getIntent().getStringExtra(LoginActivity.EXTRA_FULLNAME);
        username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        status = getIntent().getStringExtra(LoginActivity.EXTRA_STATUS);

        if (fullName == null || fullName.isEmpty()) fullName = "Pelanggan";
        if (username == null || username.isEmpty()) username = "user";
        if (status == null || status.isEmpty()) status = "User";

        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        btnLogout.setOnClickListener(v -> {
            PadangRepository.getInstance().clearCart();
            Toast.makeText(this, "Anda telah keluar", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_beranda) {
                loadFragment(BerandaFragment.newInstance(fullName, username, status));
                return true;
            } else if (id == R.id.nav_hidangan) {
                loadFragment(HidanganFragment.newInstance(fullName, status));
                return true;
            } else if (id == R.id.nav_pesanan) {
                loadFragment(PesananFragment.newInstance(fullName, username, status));
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_beranda);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void navigateToTab(int menuId) {
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(menuId);
        }
    }
}
