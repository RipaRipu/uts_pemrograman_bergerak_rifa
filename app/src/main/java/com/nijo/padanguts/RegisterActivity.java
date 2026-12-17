package com.nijo.padanguts;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.nijo.padanguts.data.PadangRepository;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private Spinner spStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etRegisterFullName);
        etUsername = findViewById(R.id.etRegisterUsername);
        etPassword = findViewById(R.id.etRegisterPassword);
        spStatus = findViewById(R.id.spRegisterStatus);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        MaterialButton btnReset = findViewById(R.id.btnRegisterReset);
        TextView tvToLogin = findViewById(R.id.tvToLogin);

        String[] roles = {"User", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> handleRegister());

        btnReset.setOnClickListener(v -> {
            etFullName.setText("");
            etUsername.setText("");
            etPassword.setText("");
            etFullName.setError(null);
            etUsername.setError(null);
            etPassword.setError(null);
            spStatus.setSelection(0);
            etFullName.requestFocus();
        });

        tvToLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String status = spStatus.getSelectedItem().toString();

        if (fullName.isEmpty()) {
            etFullName.setError("Nama lengkap wajib diisi");
            etFullName.requestFocus();
            return;
        }
        if (username.isEmpty()) {
            etUsername.setError("Username wajib diisi");
            etUsername.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi");
            etPassword.requestFocus();
            return;
        }
        if (password.length() < 4) {
            etPassword.setError("Password minimal 4 karakter");
            etPassword.requestFocus();
            return;
        }

        String error = PadangRepository.getInstance().registerAccount(fullName, username, password, status);
        if (error != null) {
            etUsername.setError(error);
            etUsername.requestFocus();
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Akun " + status + " berhasil didaftarkan!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
