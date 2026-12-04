package com.attendiq.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MarkAttendanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        AttendanceStore store = new AttendanceStore(this);
        Spinner spinner = findViewById(R.id.spinnerSubject);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvStatus = findViewById(R.id.tvStatus);
        Button btnMark = findViewById(R.id.btnMark);

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText(today);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.subjects, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        btnMark.setOnClickListener(v -> {
            String subject = spinner.getSelectedItem().toString();
            if (store.alreadyMarked(subject, today)) {
                tvStatus.setText("Already marked for " + subject + " today.");
                return;
            }
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
            store.add(subject, today, time);
            tvStatus.setText("Marked present for " + subject + " at " + time);
        });
    }
}
