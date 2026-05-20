package com.aistudycompanion.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "courses")
public class CourseEntity {
    @PrimaryKey
    private int id;
    private String title;
    private String description;
    private String summary;

    public CourseEntity(int id, String title, String description, String summary) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.summary = summary;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSummary() { return summary; }
}
