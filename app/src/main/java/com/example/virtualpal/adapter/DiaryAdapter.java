package com.example.virtualpal.adapter;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualpal.R;
import com.example.virtualpal.db.DatabaseHelper; // Import your helper

// --- NEW IMPORTS ---
// Added to format the 'long' timestamp back into a readable date
import java.text.DateFormat;
import java.util.Date;

public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.DiaryViewHolder> {

    private Context mContext;
    private Cursor mCursor; // The data source

    public DiaryAdapter(Context context, Cursor cursor) {
        mContext = context;
        mCursor = cursor;
    }

    // Inner class: Holds the views for each row
    public static class DiaryViewHolder extends RecyclerView.ViewHolder {
        public TextView contentText;
        public TextView timestampText;

        public DiaryViewHolder(@NonNull View itemView) {
            super(itemView);
            // --- NOTE ---
            // Make sure your diary_list_item.xml has TextViews with these IDs
            contentText = itemView.findViewById(R.id.textViewContent);
            timestampText = itemView.findViewById(R.id.textViewTimestamp);
        }
    }

    @NonNull
    @Override
    public DiaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // --- NOTE ---
        // Make sure you have a layout file named 'diary_list_item.xml' in res/layout
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View view = inflater.inflate(R.layout.diary_list_item, parent, false);
        return new DiaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaryViewHolder holder, int position) {
        // Move the cursor to the correct position
        if (!mCursor.moveToPosition(position)) {
            return; // If cursor is invalid, do nothing
        }

        // --- THIS IS THE UPDATED PART ---

        // 1. Get content (this is the same)
        String content = mCursor.getString(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONTENT));

        // 2. Get the timestamp as a 'long' (milliseconds) instead of a String
        long timestampInMillis = mCursor.getLong(mCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIMESTAMP));

        // 3. Convert the 'long' into a Date object
        Date date = new Date(timestampInMillis);

        // 4. Format the Date object into a readable string
        String formattedTimestamp = DateFormat.getDateTimeInstance().format(date);

        // --- END OF UPDATE ---

        // Set data to the views
        holder.contentText.setText(content);
        holder.timestampText.setText(formattedTimestamp); // Set the formatted string
    }

    @Override
    public int getItemCount() {
        return mCursor.getCount(); // Number of items is the number of rows in the cursor
    }

    // Helper method to update the cursor when data changes
    public void swapCursor(Cursor newCursor) {
        if (mCursor != null) {
            mCursor.close();
        }
        mCursor = newCursor;
        if (newCursor != null) {
            notifyDataSetChanged(); // Refresh the list
        }
    }
}