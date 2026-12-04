package com.attendiq.app;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

/** Attendance storage using SQLite via DatabaseHelper. */
public class AttendanceStore {
    private final DatabaseHelper dbHelper;

    public AttendanceStore(Context context) {
        dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public boolean alreadyMarked(String subject, String date) {
        return dbHelper.alreadyMarked(subject, date);
    }

    public void add(String subject, String date, String time) {
        AttendanceRecord record = new AttendanceRecord(subject, date, time, "Present", "");
        dbHelper.insertRecord(record);
    }

    public void add(String subject, String date, String time, String status, String remarks) {
        AttendanceRecord record = new AttendanceRecord(subject, date, time, status, remarks);
        dbHelper.insertRecord(record);
    }

    public int count() {
        return dbHelper.getRecordCount();
    }

    public List<String> getDisplayList() {
        List<String> out = new ArrayList<>();
        List<AttendanceRecord> records = dbHelper.getAllRecords();
        for (AttendanceRecord r : records) {
            out.add(r.getSubject() + "\n" + r.getDate() + "  " + r.getTime() + "  -  " + r.getStatus());
        }
        return out;
    }

    public DatabaseHelper getDbHelper() {
        return dbHelper;
    }
}
