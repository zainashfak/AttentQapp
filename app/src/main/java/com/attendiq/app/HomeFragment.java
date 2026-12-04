package com.attendiq.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvStatPresent, tvStatLate, tvStatAbsent, tvPercentage;
    private ProgressBar progressRate;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        tvGreeting = v.findViewById(R.id.tvHomeGreeting);
        tvStatPresent = v.findViewById(R.id.tvStatPresent);
        tvStatLate = v.findViewById(R.id.tvStatLate);
        tvStatAbsent = v.findViewById(R.id.tvStatAbsent);
        tvPercentage = v.findViewById(R.id.tvAttendancePercentage);
        progressRate = v.findViewById(R.id.progressRate);

        dbHelper = new DatabaseHelper(requireContext());

        SessionManager session = new SessionManager(requireContext());
        tvGreeting.setText("Welcome, " + session.getName() + "!");

        v.findViewById(R.id.btnQuickMark).setOnClickListener(view -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).selectTab(1);
            }
        });

        v.findViewById(R.id.btnQuickHistory).setOnClickListener(view -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).selectTab(2);
            }
        });

        refreshStats();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    public void refreshStats() {
        if (dbHelper == null || getContext() == null) return;
        List<AttendanceRecord> records = dbHelper.getAllRecords();

        int present = 0;
        int late = 0;
        int absent = 0;

        for (AttendanceRecord r : records) {
            String status = r.getStatus();
            if ("Present".equalsIgnoreCase(status)) {
                present++;
            } else if ("Late".equalsIgnoreCase(status)) {
                late++;
            } else if ("Absent".equalsIgnoreCase(status)) {
                absent++;
            } else {
                present++;
            }
        }

        int total = records.size();
        tvStatPresent.setText(String.valueOf(present));
        tvStatLate.setText(String.valueOf(late));
        tvStatAbsent.setText(String.valueOf(absent));

        int rate = 100;
        if (total > 0) {
            // Count Present as 100%, Late as 50%, Absent as 0%
            double score = (present * 1.0 + late * 0.5) / total * 100.0;
            rate = (int) Math.round(score);
        }

        tvPercentage.setText(rate + "%");
        progressRate.setProgress(rate);
    }
}
