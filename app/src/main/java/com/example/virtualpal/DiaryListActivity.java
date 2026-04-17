// Inside DiaryListActivity.java
package com.example.virtualpal;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.virtualpal.adapter.DiaryAdapter; // Import your adapter
import com.example.virtualpal.db.DatabaseHelper; // Import your helper
import android.content.Intent;

public class DiaryListActivity extends AppCompatActivity {

    private FloatingActionButton fabSuggestions;
    private FloatingActionButton fabReport;

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewEntries;
    private DiaryAdapter adapter;
    private FloatingActionButton fabAddEntry;

    // ... inside your DiaryListActivity class
    private FloatingActionButton fabChat; // <-- Y

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diary_list);

        dbHelper = new DatabaseHelper(this);

        // Setup RecyclerView
        recyclerViewEntries = findViewById(R.id.recyclerViewEntries);
        recyclerViewEntries.setLayoutManager(new LinearLayoutManager(this));

        // Setup Adapter with data from DB
        Cursor cursor = dbHelper.getAllEntries();
        adapter = new DiaryAdapter(this, cursor);
        recyclerViewEntries.setAdapter(adapter);

        fabChat = findViewById(R.id.fabChat);

        // Set its click listener
        fabChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to open ChatActivity
                Intent intent = new Intent(DiaryListActivity.this, ChatActivity.class);
                startActivity(intent);
            }
        });

        // Setup Floating Action Button
        fabAddEntry = findViewById(R.id.fabAddEntry);
        fabAddEntry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the NewEntryActivity
                Intent intent = new Intent(DiaryListActivity.this, NewEntryActivity.class);
                startActivity(intent);
            }
        });

        fabSuggestions = findViewById(R.id.fabSuggestions);
        fabSuggestions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to open SuggestionsHubActivity
                Intent intent = new Intent(DiaryListActivity.this, SuggestionsHubActivity.class);
                startActivity(intent);
            }
        });

        // --- Weekly Report Button ---
        fabReport = findViewById(R.id.fabReport);
        fabReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to open WeeklyReportActivity
                Intent intent = new Intent(DiaryListActivity.this, WeeklyReportActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // This is CRITICAL.
        // When you come back from NewEntryActivity, this will refresh the list.
        Cursor newCursor = dbHelper.getAllEntries();
        adapter.swapCursor(newCursor);
    }
}