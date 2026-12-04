package com.attendiq.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        SessionManager session = new SessionManager(this);
        TextInputEditText etEmail = findViewById(R.id.etEmail);
        TextInputEditText etNew = findViewById(R.id.etNewPassword);
        Button btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String newPass = etNew.getText().toString();

            if (email.isEmpty() || newPass.length() < 6) {
                Toast.makeText(this, "Enter your email and a password of 6+ characters", Toast.LENGTH_SHORT).show();
            } else if (session.resetPassword(email, newPass)) {
                Toast.makeText(this, "Password reset. Please log in.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "No account found with that email", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
