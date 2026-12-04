package com.attendiq.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvTotal, tvProfileStats;
    private SessionManager session;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName = v.findViewById(R.id.tvName);
        tvEmail = v.findViewById(R.id.tvEmail);
        tvTotal = v.findViewById(R.id.tvTotal);
        tvProfileStats = v.findViewById(R.id.tvProfileStats);

        session = new SessionManager(requireContext());
        dbHelper = new DatabaseHelper(requireContext());

        tvName.setText(session.getName());
        tvEmail.setText(session.getEmail());

        v.findViewById(R.id.btnLogout).setOnClickListener(view -> {
            session.logout();
            Intent i = new Intent(getContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        loadProfileStats();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileStats();
    }

    public void loadProfileStats() {
        if (dbHelper == null) return;
        List<AttendanceRecord> records = dbHelper.getAllRecords();
        int total = records.size();
        int present = 0, late = 0, absent = 0;

        for (AttendanceRecord r : records) {
            String status = r.getStatus();
            if ("Present".equalsIgnoreCase(status)) present++;
            else if ("Late".equalsIgnoreCase(status)) late++;
            else if ("Absent".equalsIgnoreCase(status)) absent++;
            else present++;
        }

        tvTotal.setText("Total Attendance Records: " + total);
        tvProfileStats.setText("Present: " + present + "  |  Late: " + late + "  |  Absent: " + absent);
    }
}
