package com.aistudycompanion.models;

public class Schedule {
    private String id;
    private String title;
    private String time;
    private String date;

    public Schedule(String title, String time, String date) {
        this.title = title;
        this.time = time;
        this.date = date;
    }

    public String getTitle() { return title; }
    public String getTime() { return time; }
    public String getDate() { return date; }
}
