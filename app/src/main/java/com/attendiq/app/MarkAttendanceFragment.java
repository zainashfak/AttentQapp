package com.attendiq.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MarkAttendanceFragment extends Fragment {

    private Spinner spinnerSubject;
    private TextView tvDate, tvStatus;
    private RadioGroup rgStatus;
    private RadioButton rbPresent, rbLate, rbAbsent;
    private TextInputEditText etRemarks;
    private Button btnMark;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_mark_attendance, container, false);

        spinnerSubject = v.findViewById(R.id.spinnerSubject);
        tvDate = v.findViewById(R.id.tvDate);
        tvStatus = v.findViewById(R.id.tvStatus);
        rgStatus = v.findViewById(R.id.rgStatus);
        rbPresent = v.findViewById(R.id.rbPresent);
        rbLate = v.findViewById(R.id.rbLate);
        rbAbsent = v.findViewById(R.id.rbAbsent);
        etRemarks = v.findViewById(R.id.etRemarks);
        btnMark = v.findViewById(R.id.btnMark);

        dbHelper = new DatabaseHelper(requireContext());

        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText("Date: " + today);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.subjects, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(adapter);

        btnMark.setOnClickListener(view -> markAttendance(today));

        return v;
    }

    private void markAttendance(String todayDate) {
        if (spinnerSubject.getSelectedItem() == null) return;
        String subject = spinnerSubject.getSelectedItem().toString();

        if (dbHelper.alreadyMarked(subject, todayDate)) {
            tvStatus.setText("Already marked for " + subject + " today.");
            Toast.makeText(getContext(), "Already marked for " + subject + " today!", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedStatus = "Present";
        int checkedId = rgStatus.getCheckedRadioButtonId();
        if (checkedId == R.id.rbLate) {
            selectedStatus = "Late";
        } else if (checkedId == R.id.rbAbsent) {
            selectedStatus = "Absent";
        }

        String remarks = etRemarks.getText() != null ? etRemarks.getText().toString().trim() : "";
        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        AttendanceRecord record = new AttendanceRecord(subject, todayDate, currentTime, selectedStatus, remarks);
        long id = dbHelper.insertRecord(record);

        if (id != -1) {
            tvStatus.setText("Recorded: " + selectedStatus + " for " + subject + " at " + currentTime);
            Toast.makeText(getContext(), "Attendance saved to SQLite!", Toast.LENGTH_SHORT).show();
            etRemarks.setText("");
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).notifyDataChanged();
            }
        } else {
            tvStatus.setText("Error saving attendance to database.");
        }
    }
}
