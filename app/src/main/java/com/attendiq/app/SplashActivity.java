package com.attendiq.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean loggedIn = new SessionManager(this).isLoggedIn();
            startActivity(new Intent(this, loggedIn ? DashboardActivity.class : LoginActivity.class));
            finish();
        }, 2000);
    }
}
