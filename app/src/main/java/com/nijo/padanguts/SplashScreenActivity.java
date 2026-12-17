package com.nijo.padanguts;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * SplashScreenActivity menampilkan identitas RM Padang Ni Jo selama 3 detik.
 */
public class SplashScreenActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 3000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
            finish();
        }, SPLASH_DELAY_MS);
    }
}
