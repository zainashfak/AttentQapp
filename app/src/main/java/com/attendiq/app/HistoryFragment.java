package com.attendiq.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private View layoutEmpty;
    private Spinner spinnerFilter;
    private AttendanceAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<AttendanceRecord> allRecords = new ArrayList<>();
    private List<AttendanceRecord> displayedRecords = new ArrayList<>();

    private AttendanceRecord selectedRecordForContext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_history, container, false);

        rvHistory = v.findViewById(R.id.rvHistory);
        layoutEmpty = v.findViewById(R.id.layoutEmpty);
        spinnerFilter = v.findViewById(R.id.spinnerFilter);

        dbHelper = new DatabaseHelper(requireContext());

        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AttendanceAdapter(displayedRecords);
        rvHistory.setAdapter(adapter);

        // Register for context menu
        registerForContextMenu(rvHistory);

        // Filter Spinner Setup
        String[] filterOptions = {"All Records", "Present", "Late", "Absent"};
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, filterOptions);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter(filterOptions[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Adapter Click Listeners        adapter.setOnItemClickListener((record, position) -> showRecordDetailsDialog(record));

        adapter.setOnItemLongClickListener((record, position, view) -> {
            selectedRecordForContext = record;
            showContextMenuForRecord(view, record);
        });

        adapter.setOnOverflowClickListener((record, position, anchor) -> showPopupMenuForRecord(anchor, record));

        loadData();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        if (dbHelper == null) return;
        allRecords = dbHelper.getAllRecords();
        String currentFilter = spinnerFilter.getSelectedItem() != null ?
                spinnerFilter.getSelectedItem().toString() : "All Records";
        applyFilter(currentFilter);
    }

    private void applyFilter(String filter) {
        displayedRecords.clear();
        if ("All Records".equalsIgnoreCase(filter)) {
            displayedRecords.addAll(allRecords);
        } else {
            for (AttendanceRecord r : allRecords) {
                if (filter.equalsIgnoreCase(r.getStatus())) {
                    displayedRecords.add(r);
                }
            }
        }
        adapter.updateData(new ArrayList<>(displayedRecords));
        layoutEmpty.setVisibility(displayedRecords.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Popup Menu Implementation
    private void showPopupMenuForRecord(View anchor, AttendanceRecord record) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.popup_item_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.popup_details) {
                showRecordDetailsDialog(record);
                return true;
            } else if (itemId == R.id.popup_toggle_status) {
                toggleRecordStatus(record);
                return true;
            } else if (itemId == R.id.popup_edit_remark) {
                showEditRemarksDialog(record);
                return true;
            } else if (itemId == R.id.popup_delete) {
                confirmDeleteRecord(record);
                return true;
            }
            return false;
        });
        popup.show();
    }

    // Context Menu Implementation
    private void showContextMenuForRecord(View anchor, AttendanceRecord record) {
        PopupMenu contextMenu = new PopupMenu(requireContext(), anchor);
        contextMenu.getMenuInflater().inflate(R.menu.context_menu, contextMenu.getMenu());
        contextMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.ctx_edit_remarks) {
                showEditRemarksDialog(record);
                return true;
            } else if (itemId == R.id.ctx_change_status) {
                toggleRecordStatus(record);
                return true;
            } else if (itemId == R.id.ctx_delete) {
                confirmDeleteRecord(record);
                return true;
            }
            return false;
        });
        contextMenu.show();
    }

    private void showRecordDetailsDialog(AttendanceRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle(record.getSubject())
                .setMessage("Date: " + record.getDate() + "\n" +
                        "Time: " + record.getTime() + "\n" +
                        "Status: " + record.getStatus() + "\n" +
                        "Remarks: " + (record.getRemarks().isEmpty() ? "None" : record.getRemarks()) + "\n" +
                        "Record ID: #" + record.getId())
                .setPositiveButton("OK", null)
                .show();
    }

    private void toggleRecordStatus(AttendanceRecord record) {
        String current = record.getStatus();
        String next;
        if ("Present".equalsIgnoreCase(current)) {
            next = "Late";
        } else if ("Late".equalsIgnoreCase(current)) {
            next = "Absent";
        } else {
            next = "Present";
        }
        record.setStatus(next);
        dbHelper.updateRecord(record);
        Toast.makeText(getContext(), "Status updated to " + next, Toast.LENGTH_SHORT).show();
        loadData();
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).notifyDataChanged();
        }
    }

    private void showEditRemarksDialog(AttendanceRecord record) {
        EditText input = new EditText(requireContext());
        input.setText(record.getRemarks());
        input.setSelection(input.getText().length());

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Remarks")
                .setMessage("Update note for " + record.getSubject())
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    record.setRemarks(input.getText().toString().trim());
                    dbHelper.updateRecord(record);
                    Toast.makeText(getContext(), "Remarks updated!", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteRecord(AttendanceRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete attendance record for " + record.getSubject() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteRecord(record.getId());
                    Toast.makeText(getContext(), "Record deleted", Toast.LENGTH_SHORT).show();
                    loadData();
                    if (getActivity() instanceof DashboardActivity) {
                        ((DashboardActivity) getActivity()).notifyDataChanged();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
