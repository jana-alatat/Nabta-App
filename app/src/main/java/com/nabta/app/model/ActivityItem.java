package com.nabta.app.model;

import com.google.gson.annotations.SerializedName;

// Named ActivityItem (not "Activity") to avoid clashing with android.app.Activity
public class ActivityItem {

    @SerializedName("_id")
    private String id;

    private String type;
    private String message;
    private String createdAt;

    public String getId() { return id; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }
}
