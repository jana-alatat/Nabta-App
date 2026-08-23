package com.nabta.app.model;

import com.google.gson.annotations.SerializedName;

public class Goal {

    @SerializedName("_id")
    private String id;

    private String category;
    private String title;
    private String description;
    private int targetDays;
    private int completedDays;
    private boolean completed;
    private String lastCheckInDate; // ISO date string, or null
    private int progress;           // virtual: 0-100
    private String days;            // virtual: "2 / 5 days"
    private String createdAt;

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getTargetDays() { return targetDays; }
    public int getCompletedDays() { return completedDays; }
    public boolean isCompleted() { return completed; }
    public String getLastCheckInDate() { return lastCheckInDate; }
    public int getProgress() { return progress; }
    public String getDays() { return days; }
    public String getCreatedAt() { return createdAt; }

    // Request body for creating/updating a goal
    public static class Body {
        public String category;
        public String title;
        public String description;
        public Integer targetDays;

        public Body(String category, String title, String description, Integer targetDays) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.targetDays = targetDays;
        }
    }
}
