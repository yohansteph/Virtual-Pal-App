package com.example.virtualpal;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

// Import your DatabaseHelper
import com.example.virtualpal.db.DatabaseHelper;

public class WeeklyReportActivity extends AppCompatActivity {

    private TextView textViewReportSummary;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_report);

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Find the TextView from your layout
        textViewReportSummary = findViewById(R.id.textViewReportSummary);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // We run the report logic in onResume() so that it refreshes
        // every time the user visits this screen.
        generateReport();
    }

    private void generateReport() {
        // 1. Call the new method from your DatabaseHelper
        int entryCount = dbHelper.getWeeklyEntryCount();

        // 2. Create a user-friendly summary string
        String summary;
        if (entryCount == 0) {
            summary = "You haven't written any diary entries in the last 7 days.";
        } else if (entryCount == 1) {
            summary = "You have written 1 entry in the last 7 days. Keep it up!";
        } else {
            summary = "You have written " + entryCount + " entries in the last 7 days. Great work!";
        }

        // 3. Set the text on the screen
        textViewReportSummary.setText(summary);
    }
}