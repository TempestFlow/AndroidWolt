package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.GET_CHAT_FOR_ORDER_URL;
import static com.example.prif233.Utils.Constants.SEND_MESSAGE_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prif233.R;
import com.example.prif233.Utils.RestOperations;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ChatSystem extends AppCompatActivity {

    private int orderId;
    private int userId;
    private boolean isReadOnly = false;
    
    private ListView messageListView;
    private EditText messageBodyField;
    private View sendButton;
    private TextView readOnlyNotice;
    private ChatMessageAdapter messageAdapter;
    private List<ChatMessage> messages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat_system);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        orderId = intent.getIntExtra("orderId", 0);
        userId = intent.getIntExtra("userId", 0);

        initializeViews();
        loadChat();
    }

    private void initializeViews() {
        messageListView = findViewById(R.id.messageList);
        messageBodyField = findViewById(R.id.bodyField);
        sendButton = findViewById(R.id.button6);
        readOnlyNotice = findViewById(R.id.readOnlyNotice);

        messageAdapter = new ChatMessageAdapter(this, messages, userId);
        messageListView.setAdapter(messageAdapter);
    }

    private void loadChat() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_CHAT_FOR_ORDER_URL + orderId);
                System.out.println("Chat response: " + response);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error")) {
                            JsonObject chatData = new Gson().fromJson(response, JsonObject.class);
                            
                            // Check if read-only
                            isReadOnly = chatData.has("isReadOnly") && chatData.get("isReadOnly").getAsBoolean();
                            updateReadOnlyState();
                            
                            // Parse messages
                            messages.clear();
                            if (chatData.has("messages")) {
                                JsonArray messagesArray = chatData.getAsJsonArray("messages");
                                for (int i = 0; i < messagesArray.size(); i++) {
                                    JsonObject msgObj = messagesArray.get(i).getAsJsonObject();
                                    ChatMessage msg = new ChatMessage();
                                    msg.id = msgObj.get("id").getAsInt();
                                    msg.text = msgObj.get("text").getAsString();
                                    msg.senderId = msgObj.has("senderId") ? msgObj.get("senderId").getAsInt() : 0;
                                    msg.senderName = msgObj.has("senderName") ? msgObj.get("senderName").getAsString() : "Unknown";
                                    msg.senderType = msgObj.has("senderType") ? msgObj.get("senderType").getAsString() : "";
                                    msg.dateCreated = msgObj.has("dateCreated") ? msgObj.get("dateCreated").getAsString() : "";
                                    messages.add(msg);
                                }
                            }
                            messageAdapter.notifyDataSetChanged();
                            
                            // Scroll to bottom
                            if (!messages.isEmpty()) {
                                messageListView.setSelection(messages.size() - 1);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error loading chat", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void updateReadOnlyState() {
        if (isReadOnly) {
            messageBodyField.setEnabled(false);
            messageBodyField.setHint("Chat is read-only (order completed)");
            sendButton.setEnabled(false);
            sendButton.setAlpha(0.5f);
            if (readOnlyNotice != null) {
                readOnlyNotice.setVisibility(View.VISIBLE);
            }
        } else {
            messageBodyField.setEnabled(true);
            messageBodyField.setHint("Type your message...");
            sendButton.setEnabled(true);
            sendButton.setAlpha(1.0f);
            if (readOnlyNotice != null) {
                readOnlyNotice.setVisibility(View.GONE);
            }
        }
    }

    public void sendMessage(View view) {
        if (isReadOnly) {
            Toast.makeText(this, "Chat is read-only for completed orders", Toast.LENGTH_SHORT).show();
            return;
        }

        String messageText = messageBodyField.getText().toString().trim();
        if (messageText.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build request JSON matching our API
        JsonObject messageJson = new JsonObject();
        messageJson.addProperty("senderId", userId);
        messageJson.addProperty("message", messageText);

        String requestBody = new Gson().toJson(messageJson);
        String url = SEND_MESSAGE_URL + orderId + "/send";

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPost(url, requestBody);
                System.out.println("Send message response: " + response);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error")) {
                            JsonObject result = new Gson().fromJson(response, JsonObject.class);
                            if (result.has("success") && result.get("success").getAsBoolean()) {
                                messageBodyField.setText("");
                                loadChat(); // Reload to show new message
                            } else {
                                String error = result.has("error") ? result.get("error").getAsString() : "Failed to send";
                                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        // Message might have been sent successfully
                        messageBodyField.setText("");
                        loadChat();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // Inner class for chat messages
    public static class ChatMessage {
        public int id;
        public String text;
        public int senderId;
        public String senderName;
        public String senderType;
        public String dateCreated;
    }
}
