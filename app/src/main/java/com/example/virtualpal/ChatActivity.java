package com.example.virtualpal;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Looper;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log; // <-- New import
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;

// --- New Volley Imports ---
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import com.example.virtualpal.adapter.ChatAdapter;
import com.example.virtualpal.model.ChatMessage;

// --- New JSON Imports ---
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    // --- Declare UI Components ---
    private RecyclerView recyclerViewChat;
    private EditText editTextMessage;
    private ImageButton buttonSend;

    // --- Declare Adapter & Data List ---
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;

    // --- New Volley Variable ---
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // --- Find Views ---
        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSend = findViewById(R.id.buttonSend);

        // --- Setup Adapter ---
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList, this);

        // --- Setup RecyclerView ---
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(chatAdapter);

        // --- New: Initialize Volley RequestQueue ---
        requestQueue = Volley.newRequestQueue(this);

        // --- Send Button Click Logic ---
        buttonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messageText = editTextMessage.getText().toString().trim();
                if (!messageText.isEmpty()) {
                    sendMessage(messageText);
                }
            }
        });

        // --- Add a welcome message from the Pal ---
        addPalMessage("Hi there! How are you feeling today? Write down your thoughts or just say hello.");
    }

    /**
     * Handles the logic for sending a message
     */
    private void sendMessage(String messageText) {
        // 1. Create a user message and add it to the adapter
        ChatMessage userMessage = new ChatMessage(messageText, true); // true = isUser
        chatAdapter.addMessage(userMessage);

        // 2. Clear the edit text
        editTextMessage.setText("");

        // 3. Scroll to the new message
        recyclerViewChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);

        // 4. Get the bot's response
        getBotResponse(messageText);
    }

    /**
     * Implements the bot logic.
     * UPDATED: Calls the API if "music" is detected.
     */
    private void getBotResponse(String userMessage) {
        String lowerCaseMessage = userMessage.toLowerCase();

        // --- Keyword Logic ---
        if (lowerCaseMessage.contains("hello") || lowerCaseMessage.contains("hi")) {
            addPalMessage("Hello! I'm here to listen.");
        } else if (lowerCaseMessage.contains("sad") || lowerCaseMessage.contains("upset") || lowerCaseMessage.contains("down")) {
            addPalMessage("I'm sorry to hear that. Would you like to listen to a song? Type 'music' to get a suggestion.");
        } else if (lowerCaseMessage.contains("music") || lowerCaseMessage.contains("song")) {
            // --- THIS IS THE UPDATED PART ---
            addPalMessage("Sure, I'll look for a calming song for you...");
            fetchMusicSuggestion(); // Call the new API method
        } else if (lowerCaseMessage.contains("how are you")) {
            addPalMessage("I'm a bot, but I'm fully operational! How can I help you today?");
        } else {
            addPalMessage("Thanks for sharing. Tell me more.");
        }
    }

    /**
     * --- NEW METHOD ---
     * Uses Volley to fetch data from the Last.fm API
     */
    /**
     * --- NEW: This method calls the external API using Volley ---
     */
    private void fetchMusicSuggestion() {
        // 1. Add a "thinking" message so the user knows something is happening
        addPalMessage("Searching for some calming music for you...");

        // 2. Define the API URL (iTunes Search for 1 "calming music" song)
        //    *** This API needs NO KEY! ***
        String url = "https://itunes.apple.com/search?term=calming+music&entity=song&limit=1";

        // 3. Create the JSON Request
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {

                    @Override
                    public void onResponse(JSONObject response) {
                        // 4. This code runs if the API call is SUCCESSFUL
                        try {
                            JSONArray results = response.getJSONArray("results");
                            if (results.length() > 0) {
                                JSONObject song = results.getJSONObject(0);
                                String trackName = song.getString("trackName");
                                String artistName = song.getString("artistName");
                                String trackViewUrl = song.getString("trackViewUrl");

                                // THIS is what will display:
                                String finalMessage = "I found a song you might like: '" + trackName +
                                        "' by " + artistName + ". You can listen here: " + trackViewUrl;
                                addPalMessage(finalMessage);
                            } else {
                                addPalMessage("I couldn't find any songs, but try 'calming music' on YouTube!");
                            }
                        } catch (Exception e) {
                            addPalMessage("Sorry, I had trouble understanding the music data.");
                        }
                    }
                }, new Response.ErrorListener() {

                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // 5. This code runs if the API call FAILS
                        addPalMessage("Sorry, I had trouble connecting to the music service right now.");
                    }
                });

        // 6. Add the request to the queue to actually run it
        requestQueue.add(jsonObjectRequest);
    }

    /**
     * A helper method to add a Pal message with a slight delay
     */
    private void addPalMessage(String messageText) {
        // We add a 1-second delay to make it feel more like a real conversation
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                ChatMessage palMessage = new ChatMessage(messageText, false); // false = isUser
                chatAdapter.addMessage(palMessage);
                // Scroll to the new message
                recyclerViewChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
            }
        }, 1000); // 1000 milliseconds = 1 second
    }
}