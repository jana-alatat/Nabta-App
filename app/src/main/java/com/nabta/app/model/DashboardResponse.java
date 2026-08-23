package com.nabta.app.model;

import java.util.List;

public class DashboardResponse {

    public static class UserInfo {
        private String name;
        private int level;
        private int xp;
        private int xpIntoLevelPercent;
        private int xpUntilNextLevel;

        public String getName() { return name; }
        public int getLevel() { return level; }
        public int getXp() { return xp; }
        public int getXpIntoLevelPercent() { return xpIntoLevelPercent; }
        public int getXpUntilNextLevel() { return xpUntilNextLevel; }
    }

    public static class Today {
        private int goalsCompleted;
        private int totalGoals;
        private int completionPercent;

        public int getGoalsCompleted() { return goalsCompleted; }
        public int getTotalGoals() { return totalGoals; }
        public int getCompletionPercent() { return completionPercent; }
    }

    public static class Stats {
        private int streak;
        private int goalsCompleted;
        private int totalXP;
        private int daysGrowing;

        public int getStreak() { return streak; }
        public int getGoalsCompleted() { return goalsCompleted; }
        public int getTotalXP() { return totalXP; }
        public int getDaysGrowing() { return daysGrowing; }
    }

    private UserInfo user;
    private Today today;
    private Stats stats;
    private List<Goal> goals;
    private List<ActivityItem> recentActivity;

    public UserInfo getUser() { return user; }
    public Today getToday() { return today; }
    public Stats getStats() { return stats; }
    public List<Goal> getGoals() { return goals; }
    public List<ActivityItem> getRecentActivity() { return recentActivity; }
}
