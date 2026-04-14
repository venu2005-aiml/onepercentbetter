package com.example.onepercentbetter;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvGoalDisplay;
    private TextView tvStreak;
    private TextView tvImprovement;
    private TextView tvQuote;
    private ProgressBar progressBar;
    private Button btnAddGoal;
    private Button btnMarkDone;
    private EditText etGoal;
    private SharedPreferences prefs;
    private int streak;

    private final String[] quotes = {
            "Small steps every day lead to big results.",
            "1% better every day = 37x better in a year.",
            "Don't stop when you're tired. Stop when you're done.",
            "Discipline is choosing between what you want now and what you want most.",
            "Success is the sum of small efforts repeated daily.",
            "Push yourself because no one else will do it for you.",
            "Great things never come from comfort zones.",
            "Dream it. Wish it. Do it.",
            "The harder you work, the luckier you get.",
            "Wake up with determination. Go to bed with satisfaction."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etGoal        = findViewById(R.id.etGoal);
        tvGoalDisplay = findViewById(R.id.tvGoalDisplay);
        tvStreak      = findViewById(R.id.tvStreak);
        tvImprovement = findViewById(R.id.tvImprovement);
        tvQuote       = findViewById(R.id.tvQuote);
        progressBar   = findViewById(R.id.progressBar);
        btnAddGoal    = findViewById(R.id.btnAddGoal);
        btnMarkDone   = findViewById(R.id.btnMarkDone);

        prefs  = getSharedPreferences("OnePercentBetter", MODE_PRIVATE);
        streak = prefs.getInt("streak", 0);

        progressBar.setMax(100);

        // Random quote
        int randomIndex = new Random().nextInt(quotes.length);
        tvQuote.setText(quotes[randomIndex]);

        // Load saved goal
        String savedGoal = prefs.getString("goal", "");
        if (!savedGoal.isEmpty()) {
            tvGoalDisplay.setText(savedGoal);
        }

        // Load completion status
        boolean done = prefs.getBoolean("done", false);
        btnMarkDone.setText(done ? "✔ COMPLETED" : "✔ MARK AS DONE");

        updateUI();

        // Add Goal button
        btnAddGoal.setOnClickListener(v -> {
            animateButton(btnAddGoal);
            String goal = etGoal.getText().toString().trim();
            if (!goal.isEmpty()) {
                tvGoalDisplay.setText(goal);
                prefs.edit().putString("goal", goal).apply();
                prefs.edit().putBoolean("done", false).apply();
                btnMarkDone.setText("✔ MARK AS DONE");
                etGoal.setText("");
                Toast.makeText(this, "Goal Added! ✅", Toast.LENGTH_SHORT).show();
            }
        });

        // Mark Done button
        btnMarkDone.setOnClickListener(v -> {
            animateButton(btnMarkDone);
            boolean alreadyDone = prefs.getBoolean("done", false);
            if (!alreadyDone) {
                streak++;
                prefs.edit().putInt("streak", streak).apply();
                prefs.edit().putBoolean("done", true).apply();
                btnMarkDone.setText("✔ COMPLETED");
                updateUI();
            } else {
                tvStreak.setText(String.format(Locale.getDefault(),
                        "🔥 Already done! Streak: %d days", streak));
            }
        });

        // Schedule daily reminder at 8 PM
        scheduleDailyReminder();
    }

    private void animateButton(Button button) {
        android.view.animation.Animation anim = AnimationUtils.loadAnimation(
                this, android.R.anim.fade_in);
        anim.setDuration(200);
        button.startAnimation(anim);
    }

    private void updateUI() {
        int improvement = Math.min(streak, 100);
        tvStreak.setText(String.format(Locale.getDefault(),
                "🔥 Streak: %d days", streak));
        tvImprovement.setText(String.format(Locale.getDefault(),
                "⚡ %d%%", improvement));
        progressBar.setProgress(improvement);
    }

    private void scheduleDailyReminder() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Set to 8:00 PM daily
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 20);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        // If 8 PM already passed today, schedule tomorrow
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent);
    }
}