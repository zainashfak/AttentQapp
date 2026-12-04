package com.attendiq.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "attendiq.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ATTENDANCE = "attendance_records";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_SUBJECT = "subject";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_REMARKS = "remarks";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_ATTENDANCE + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_SUBJECT + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_TIME + " TEXT, " +
                    COLUMN_STATUS + " TEXT, " +
                    COLUMN_REMARKS + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        onCreate(db);
    }

    public long insertRecord(AttendanceRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SUBJECT, record.getSubject());
        values.put(COLUMN_DATE, record.getDate());
        values.put(COLUMN_TIME, record.getTime());
        values.put(COLUMN_STATUS, record.getStatus());
        values.put(COLUMN_REMARKS, record.getRemarks() != null ? record.getRemarks() : "");

        long id = db.insert(TABLE_ATTENDANCE, null, values);
        db.close();
        return id;
    }

    public List<AttendanceRecord> getAllRecords() {
        List<AttendanceRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_ATTENDANCE + " ORDER BY " + COLUMN_ID + " DESC";
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                AttendanceRecord record = new AttendanceRecord();
                record.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                record.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT)));
                record.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                record.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME)));
                record.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
                record.setRemarks(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMARKS)));
                records.add(record);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return records;
    }

    public boolean updateRecord(AttendanceRecord record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SUBJECT, record.getSubject());
        values.put(COLUMN_DATE, record.getDate());
        values.put(COLUMN_TIME, record.getTime());
        values.put(COLUMN_STATUS, record.getStatus());
        values.put(COLUMN_REMARKS, record.getRemarks());

        int rows = db.update(TABLE_ATTENDANCE, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(record.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteRecord(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_ATTENDANCE, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public int getRecordCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_ATTENDANCE, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public boolean alreadyMarked(String subject, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ATTENDANCE, new String[]{COLUMN_ID},
                COLUMN_SUBJECT + "=? AND " + COLUMN_DATE + "=?",
                new String[]{subject, date}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public void clearAll() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ATTENDANCE, null, null);
        db.close();
    }
}
