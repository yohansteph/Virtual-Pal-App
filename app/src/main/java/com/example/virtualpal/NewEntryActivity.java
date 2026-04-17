// Inside NewEntryActivity.java
package com.example.virtualpal;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.virtualpal.db.DatabaseHelper; // Import your helper

public class NewEntryActivity extends AppCompatActivity {

    private EditText editTextEntry;
    private Button buttonSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_entry);

        // Initialize views
        editTextEntry = findViewById(R.id.editTextEntry);
        buttonSave = findViewById(R.id.buttonSave);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Set click listener for the save button
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEntry();
            }
        });
    }

    private void saveEntry() {
        String content = editTextEntry.getText().toString().trim();

        if (content.isEmpty()) {
            Toast.makeText(this, "Please write something", Toast.LENGTH_SHORT).show();
        } else {
            // Use the addEntry method from DatabaseHelper
            boolean isInserted = dbHelper.addEntry(content);

            if (isInserted) {
                Toast.makeText(this, "Entry saved", Toast.LENGTH_SHORT).show();
                finish(); // Close this activity and go back to the list
            } else {
                Toast.makeText(this, "Error saving entry", Toast.LENGTH_SHORT).show();
            }
        }
    }
}