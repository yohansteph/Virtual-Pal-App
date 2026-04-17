package com.example.virtualpal.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Date;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "VirtualPal.db";
    // --- CHANGE 1 ---
    // Incremented version to 2. This will trigger onUpgrade()
    // and delete the old table, rebuilding it with the new schema.
    private static final int DATABASE_VERSION = 2;

    // Table Info
    public static final String TABLE_DIARY = "diary_entries";
    public static final String COLUMN_ID = "_id"; // Standard practice to name it _id
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_TIMESTAMP = "timestamp";

    // Create Table SQL Query
    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_DIARY + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_CONTENT + " TEXT," +
                    // --- CHANGE 2 ---
                    // Changed from TEXT to INTEGER to store milliseconds
                    COLUMN_TIMESTAMP + " INTEGER" +
                    ")";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // This runs only when the database is created for the first time
        // or after it has been dropped by onUpgrade()
        db.execSQL(SQL_CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // This runs if you change DATABASE_VERSION
        // This simple version drops the old table and all its data.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DIARY);
        onCreate(db);
    }

    // --- CRUD Operations (Create, Read, Update, Delete) ---

    /**
     * This is your WRITE operation.
     */
    public boolean addEntry(String content) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // --- CHANGE 3 ---
        // Get current timestamp as milliseconds (a 'long' integer)
        // instead of a formatted String.
        long timestamp = new Date().getTime();

        values.put(COLUMN_CONTENT, content);
        values.put(COLUMN_TIMESTAMP, timestamp); // Stores the 'long' value

        // insert() returns the row ID of the new entry, or -1 if an error occurred
        long result = db.insert(TABLE_DIARY, null, values);
        db.close(); // Close database connection
        return (result != -1); // Return true if insert was successful
    }

    /**
     * This is your READ operation.
     * This will be used by you (Member 1) and Member 3.
     */
    public Cursor getAllEntries() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Query the database, order by ID descending (newest first)
        return db.query(
                TABLE_DIARY,
                null, // All columns
                null, // No 'where' clause
                null, // No 'where' args
                null, // No 'group by'
                null, // No 'having'
                COLUMN_TIMESTAMP + " DESC" // Order by timestamp (newest first)
        );
    }

    /**
     * --- NEW METHOD for Phase 3 ---
     * This is the new READ operation for the weekly report.
     * It gets all entries from the last 7 days.
     */
    public Cursor getEntriesForLast7Days() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Calculate the timestamp for 7 days ago
        // (7 days * 24 hours * 60 minutes * 60 seconds * 1000 milliseconds)
        long sevenDaysInMillis = 7L * 24 * 60 * 60 * 1000;
        long currentTime = new Date().getTime();
        long sevenDaysAgoTime = currentTime - sevenDaysInMillis;

        // Define the 'where' clause to find timestamps
        // greater than or equal to 7 days ago.
        String selection = COLUMN_TIMESTAMP + " >= ?";

        // Define the 'where' arguments
        String[] selectionArgs = { String.valueOf(sevenDaysAgoTime) };

        // Query the database
        return db.query(
                TABLE_DIARY,
                null, // All columns
                selection, // 'where' clause
                selectionArgs, // 'where' args
                null, // No 'group by'
                null, // No 'having'
                COLUMN_TIMESTAMP + " DESC" // Order by timestamp (newest first)
        );
    }

    /**
     * --- NEW METHOD TO FIX THE ERROR ---
     * This is the method your WeeklyReportActivity is trying to call.
     * It counts the number of entries from the last 7 days.
     */
    public int getWeeklyEntryCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        // Calculate the timestamp for 7 days ago
        long sevenDaysInMillis = 7L * 24 * 60 * 60 * 1000;
        long currentTime = new Date().getTime();
        long sevenDaysAgoTime = currentTime - sevenDaysInMillis;

        // Define the 'where' clause
        String selection = COLUMN_TIMESTAMP + " >= ?";
        // Define the 'where' arguments
        String[] selectionArgs = { String.valueOf(sevenDaysAgoTime) };

        // Use a rawQuery to get the count directly
        String query = "SELECT COUNT(*) FROM " + TABLE_DIARY + " WHERE " + selection;
        Cursor cursor = db.rawQuery(query, selectionArgs);

        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0); // COUNT(*) is in the first column (index 0)
            }
            cursor.close();
        }

        // This method returns an int, not a cursor, so we can close the db.
        db.close();

        return count;
    }
}