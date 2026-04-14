package com.example.onepercentbetter;

import java.time.LocalDate;

public class StreakTracker {

    private PreferencesManager prefsManager;

    public StreakTracker(PreferencesManager prefsManager) {
        this.prefsManager = prefsManager;
    }

    public void markAsDone() {
        LocalDate today = LocalDate.now();
        String todayStr = today.toString();
        String lastDateStr = prefsManager.loadLastCompletedDate();
        int streak = prefsManager.loadStreakCount();

        if (todayStr.equals(lastDateStr)) {
            return; // Already done today
        }

        if (lastDateStr != null &&
                lastDateStr.equals(today.minusDays(1).toString())) {
            streak++; // Continue streak
        } else {
            streak = 1; // Reset
        }

        prefsManager.saveStreakCount(streak);
        prefsManager.saveLastCompletedDate(todayStr);
    }

    public int getStreak() {
        return prefsManager.loadStreakCount();
    }
}