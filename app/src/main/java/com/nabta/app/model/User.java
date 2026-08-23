package com.nabta.app.model;

import com.google.gson.annotations.SerializedName;

public class User {

    @SerializedName("_id")
    private String id;

    private String name;
    private String email;
    private int xp;
    private int streak;
    private int level;
    private Settings settings;
    private String createdAt;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getXp() { return xp; }
    public int getStreak() { return streak; }
    public int getLevel() { return level; }
    public Settings getSettings() { return settings; }
    public String getCreatedAt() { return createdAt; }
}
