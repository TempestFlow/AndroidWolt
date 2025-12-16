package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.GET_ORDERS_BY_BUYER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prif233.R;
import com.example.prif233.Utils.LocalDateAdapter;
import com.example.prif233.Utils.RestOperations;
import com.example.prif233.model.FoodOrder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MyOrders extends AppCompatActivity {

    private int userId;
    private ListView ordersListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_orders);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        userId = intent.getIntExtra("id", 0);
        
        ordersListView = findViewById(R.id.myOrderList);
        
        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload orders when returning from chat/review
        loadOrders();
    }

    private void loadOrders() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_ORDERS_BY_BUYER_URL + userId);
                System.out.println("Orders response: " + response);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error")) {
                            GsonBuilder gsonBuilder = new GsonBuilder();
                            gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                            Gson gson = gsonBuilder.create();
                            
                            Type ordersListType = new TypeToken<List<FoodOrder>>() {}.getType();
                            List<FoodOrder> ordersList = gson.fromJson(response, ordersListType);
                            
                            MyOrdersAdapter adapter = new MyOrdersAdapter(this, ordersList);
                            ordersListView.setAdapter(adapter);

                            ordersListView.setOnItemClickListener((parent, view, position, id) -> {
                                FoodOrder selectedOrder = ordersList.get(position);
                                showOrderOptions(selectedOrder);
                            });
                            
                            if (ordersList.isEmpty()) {
                                Toast.makeText(this, "No orders yet", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Failed to load orders", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing orders", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showOrderOptions(FoodOrder order) {
        // For now, go directly to chat
        // TODO: Add dialog with options: Chat, Review, Cancel
        Intent intent = new Intent(MyOrders.this, ChatSystem.class);
        intent.putExtra("orderId", order.getId());
        intent.putExtra("userId", userId);
        startActivity(intent);
    }
}
