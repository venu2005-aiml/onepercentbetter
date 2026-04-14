package com.example.onepercentbetter;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {

    private static final String PREF_NAME     = "MyAppPrefs";
    private static final String KEY_GOAL      = "daily_goal";
    private static final String KEY_STREAK    = "streak_count";
    private static final String KEY_DONE      = "completion_status";
    private static final String KEY_LAST_DATE = "last_completed_date";

    private SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveDailyGoal(String goal) {
        prefs.edit().putString(KEY_GOAL, goal).apply();
    }

    public String loadDailyGoal() {
        return prefs.getString(KEY_GOAL, "");
    }

    public void saveStreakCount(int streak) {
        prefs.edit().putInt(KEY_STREAK, streak).apply();
    }

    public int loadStreakCount() {
        return prefs.getInt(KEY_STREAK, 0);
    }

    public void saveCompletionStatus(boolean done) {
        prefs.edit().putBoolean(KEY_DONE, done).apply();
    }

    public boolean loadCompletionStatus() {
        return prefs.getBoolean(KEY_DONE, false);
    }

    public void saveLastCompletedDate(String date) {
        prefs.edit().putString(KEY_LAST_DATE, date).apply();
    }

    public String loadLastCompletedDate() {
        return prefs.getString(KEY_LAST_DATE, null);
    }
}