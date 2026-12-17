package com.nijo.padanguts;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.nijo.padanguts.data.PadangRepository;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_FULLNAME = "extra_fullname";
    public static final String EXTRA_USERNAME = "extra_username";
    public static final String EXTRA_STATUS = "extra_status";

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private Spinner spStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etLoginUsername);
        etPassword = findViewById(R.id.etLoginPassword);
        spStatus = findViewById(R.id.spLoginStatus);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnReset = findViewById(R.id.btnLoginReset);
        TextView tvToRegister = findViewById(R.id.tvToRegister);

        String[] roles = {"Admin", "User"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);

        btnLogin.setOnClickListener(v -> handleLogin());

        btnReset.setOnClickListener(v -> {
            etUsername.setText("");
            etPassword.setText("");
            etUsername.setError(null);
            etPassword.setError(null);
            spStatus.setSelection(0);
            etUsername.requestFocus();
        });

        tvToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void handleLogin() {
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String status = spStatus.getSelectedItem().toString();

        if (username.isEmpty()) {
            etUsername.setError("Username wajib diisi");
            etUsername.requestFocus();
            Toast.makeText(this, "Username tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password wajib diisi");
            etPassword.requestFocus();
            Toast.makeText(this, "Password tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        PadangRepository.AuthResult result = PadangRepository.getInstance().authenticate(username, password, status);
        if (result.account != null) {
            Toast.makeText(this, "Salamaik datang, " + result.account.getFullName() + "!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            intent.putExtra(EXTRA_FULLNAME, result.account.getFullName());
            intent.putExtra(EXTRA_USERNAME, result.account.getUsername());
            intent.putExtra(EXTRA_STATUS, result.account.getStatus());
            startActivity(intent);
            finish();
        } else {
            if (result.errorMessage.toLowerCase().contains("password")) {
                etPassword.setError(result.errorMessage);
                etPassword.requestFocus();
            } else if (result.errorMessage.toLowerCase().contains("username")) {
                etUsername.setError(result.errorMessage);
                etUsername.requestFocus();
            }
            Toast.makeText(this, result.errorMessage, Toast.LENGTH_LONG).show();
        }
    }
}
