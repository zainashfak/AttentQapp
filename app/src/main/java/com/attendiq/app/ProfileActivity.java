package com.attendiq.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.tvName)).setText(session.getName());
        ((TextView) findViewById(R.id.tvEmail)).setText(session.getEmail());
        ((TextView) findViewById(R.id.tvTotal)).setText(
                "Total attendance marked: " + new AttendanceStore(this).count());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
