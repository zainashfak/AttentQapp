package com.attendiq.app;

public class AttendanceRecord {
    private long id;
    private String subject;
    private String date;
    private String time;
    private String status;
    private String remarks;

    public AttendanceRecord() {
    }

    public AttendanceRecord(long id, String subject, String date, String time, String status, String remarks) {
        this.id = id;
        this.subject = subject;
        this.date = date;
        this.time = time;
        this.status = status;
        this.remarks = remarks;
    }

    public AttendanceRecord(String subject, String date, String time, String status, String remarks) {
        this(-1, subject, date, time, status, remarks);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
