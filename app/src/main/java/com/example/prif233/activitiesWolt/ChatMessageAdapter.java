package com.example.prif233.activitiesWolt;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.example.prif233.R;

import java.util.List;

public class ChatMessageAdapter extends ArrayAdapter<ChatSystem.ChatMessage> {
    
    private int currentUserId;

    public ChatMessageAdapter(@NonNull Context context, @NonNull List<ChatSystem.ChatMessage> messages, int currentUserId) {
        super(context, 0, messages);
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_chat_message, parent, false);
        }

        ChatSystem.ChatMessage message = getItem(position);
        
        CardView messageCard = convertView.findViewById(R.id.messageCard);
        TextView senderName = convertView.findViewById(R.id.messageSender);
        TextView messageText = convertView.findViewById(R.id.messageText);
        TextView messageTime = convertView.findViewById(R.id.messageTime);
        LinearLayout messageContainer = convertView.findViewById(R.id.messageContainer);

        if (message != null) {
            // Set message content
            messageText.setText(message.text);
            
            // Format sender info
            String senderInfo = message.senderName;
            if (message.senderType != null && !message.senderType.isEmpty()) {
                senderInfo += " (" + message.senderType + ")";
            }
            senderName.setText(senderInfo);
            
            // Set time
            if (message.dateCreated != null && !message.dateCreated.isEmpty()) {
                messageTime.setText(message.dateCreated);
                messageTime.setVisibility(View.VISIBLE);
            } else {
                messageTime.setVisibility(View.GONE);
            }

            // Align message based on sender
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) messageCard.getLayoutParams();
            if (message.senderId == currentUserId) {
                // My message - align right
                params.gravity = Gravity.END;
                messageCard.setCardBackgroundColor(getContext().getResources().getColor(android.R.color.holo_blue_light));
            } else {
                // Other's message - align left
                params.gravity = Gravity.START;
                messageCard.setCardBackgroundColor(getContext().getResources().getColor(android.R.color.white));
            }
            messageCard.setLayoutParams(params);
        }

        return convertView;
    }
}
