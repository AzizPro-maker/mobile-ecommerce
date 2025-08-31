package com.example.arfathstore.splash;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arfathstore.MainActivity;
import com.example.arfathstore.R;
import com.example.arfathstore.auth.LoginActivity;

// SplashActivity.java
public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            // Check if user is already logged in or as guest
            SharedPreferences sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
            boolean isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false);
            boolean isGuest = sharedPreferences.getBoolean("is_guest", false);

            if (isLoggedIn || isGuest) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, com.example.arfathstore.auth.LoginActivity.class));
            }
            finish();
        }, 2000); // 2 seconds delay
    }
}