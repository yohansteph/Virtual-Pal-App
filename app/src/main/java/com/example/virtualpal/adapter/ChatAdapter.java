package com.example.virtualpal.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualpal.R;
import com.example.virtualpal.model.ChatMessage; // Import your new model class

import java.util.ArrayList;
import java.util.List;

/**
 * This adapter is more complex because it handles TWO different view types.
 * 1. A bubble for the User
 * 2. A bubble for the Pal
 */
public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    // --- Constants for the two view types ---
    private static final int VIEW_TYPE_USER_MESSAGE = 1;
    private static final int VIEW_TYPE_PAL_MESSAGE = 2;

    private Context mContext;
    private List<ChatMessage> mMessageList;

    // --- THIS IS THE FIXED CONSTRUCTOR ---
    /**
     * The constructor now accepts the list from the activity
     * instead of creating a new empty one.
     */
    public ChatAdapter(List<ChatMessage> messageList, Context context) {
        mContext = context;
        mMessageList = messageList; // This is the fix
    }

    // --- This is the new, most important method ---
    /**
     * This method tells the RecyclerView which layout to use for a given position.
     */
    @Override
    public int getItemViewType(int position) {
        ChatMessage message = mMessageList.get(position);

        if (message.isUser()) {
            return VIEW_TYPE_USER_MESSAGE;
        } else {
            return VIEW_TYPE_PAL_MESSAGE;
        }
    }

    /**
     * This method creates the correct ViewHolder based on the "viewType"
     * that getItemViewType() returned.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        // We check the viewType and inflate the correct layout file
        if (viewType == VIEW_TYPE_USER_MESSAGE) {
            view = LayoutInflater.from(mContext).inflate(R.layout.chat_item_user, parent, false);
            return new UserMessageViewHolder(view);
        } else { // It must be VIEW_TYPE_PAL_MESSAGE
            view = LayoutInflater.from(mContext).inflate(R.layout.chat_item_pal, parent, false);
            return new PalMessageViewHolder(view);
        }
    }

    /**
     * This method binds the data to the correct ViewHolder.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = mMessageList.get(position);

        // We check which type of holder we have and cast it to get the correct TextView
        if (holder.getItemViewType() == VIEW_TYPE_USER_MESSAGE) {
            ((UserMessageViewHolder) holder).userMessageText.setText(message.getMessage());
        } else {
            ((PalMessageViewHolder) holder).palMessageText.setText(message.getMessage());
        }
    }

    @Override
    public int getItemCount() {
        return mMessageList.size();
    }

    /**
     * This is a helper method our ChatActivity will use.
     * It adds a new message to the list and tells the adapter to refresh.
     */
    public void addMessage(ChatMessage message) {
        mMessageList.add(message);
        // Notify that a new item has been inserted at the end of the list
        notifyItemInserted(mMessageList.size() - 1);
    }


    // --- We need TWO ViewHolder classes, one for each layout ---

    /**
     * ViewHolder for the USER's message (chat_item_user.xml)
     */
    private class UserMessageViewHolder extends RecyclerView.ViewHolder {
        TextView userMessageText;

        public UserMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            userMessageText = itemView.findViewById(R.id.textViewUserMessage);
        }
    }

    /**
     * ViewHolder for the PAL's message (chat_item_pal.xml)
     */
    private class PalMessageViewHolder extends RecyclerView.ViewHolder {
        TextView palMessageText;

        public PalMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            palMessageText = itemView.findViewById(R.id.textViewPalMessage);
        }
    }
}