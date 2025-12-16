package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.CREATE_ORDER_URL;
import static com.example.prif233.Utils.Constants.GET_RESTAURANT_MENU_URL;
import static com.example.prif233.Utils.Constants.PRICING_INFO_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.prif233.R;
import com.example.prif233.Utils.LocalDateTimeAdapter;
import com.example.prif233.Utils.RestOperations;
import com.example.prif233.model.Cuisine;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MenuActivity extends AppCompatActivity implements MenuAdapter.OnQuantityChangeListener {

    private int userId;
    private int restaurantId;
    private int userLoyaltyPoints;
    private MenuAdapter menuAdapter;
    private TextView orderTotalTextView;
    private TextView orderItemsCountTextView;
    private TextView peakHourInfoTextView;
    private TextView loyaltyPointsTextView;
    private CheckBox useLoyaltyPointsCheckbox;
    private Button placeOrderButton;
    
    private boolean isPeakHour = false;
    private double peakMultiplier = 1.0;
    private boolean isOrderInProgress = false; // Prevent duplicate orders

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        userId = intent.getIntExtra("userId", 0);
        restaurantId = intent.getIntExtra("restaurantId", 0);
        userLoyaltyPoints = intent.getIntExtra("loyaltyPoints", 0);

        initializeViews();
        loadPricingInfo();
        loadMenu();
    }

    private void initializeViews() {
        orderTotalTextView = findViewById(R.id.orderTotal);
        orderItemsCountTextView = findViewById(R.id.orderItemsCount);
        peakHourInfoTextView = findViewById(R.id.peakHourInfo);
        loyaltyPointsTextView = findViewById(R.id.loyaltyPointsInfo);
        useLoyaltyPointsCheckbox = findViewById(R.id.useLoyaltyPoints);
        placeOrderButton = findViewById(R.id.btnPlaceOrder);

        // Show loyalty points if available
        if (loyaltyPointsTextView != null) {
            loyaltyPointsTextView.setText("(" + userLoyaltyPoints + " points = €" + 
                    String.format("%.2f", userLoyaltyPoints / 100.0) + ")");
        }

        // Setup checkbox listener
        if (useLoyaltyPointsCheckbox != null) {
            useLoyaltyPointsCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                updateOrderSummary();
            });
        }
    }

    private void loadPricingInfo() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(PRICING_INFO_URL);
                handler.post(() -> {
                    if (!response.equals("Error")) {
                        try {
                            JsonObject pricing = new Gson().fromJson(response, JsonObject.class);
                            isPeakHour = pricing.get("isPeakHour").getAsBoolean();
                            peakMultiplier = pricing.get("currentMultiplier").getAsDouble();
                            
                            if (peakHourInfoTextView != null) {
                                if (isPeakHour) {
                                    peakHourInfoTextView.setText("🔥 Peak hour: +" + 
                                            Math.round((peakMultiplier - 1) * 100) + "% surcharge");
                                    peakHourInfoTextView.setVisibility(View.VISIBLE);
                                } else {
                                    peakHourInfoTextView.setText("✓ Regular pricing");
                                    peakHourInfoTextView.setVisibility(View.VISIBLE);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void loadMenu() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_RESTAURANT_MENU_URL + restaurantId + "/menu");
                System.out.println("Menu response: " + response);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error") && !response.isEmpty()) {
                            GsonBuilder gsonBuilder = new GsonBuilder();
                            gsonBuilder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
                            Gson gsonMenu = gsonBuilder.setPrettyPrinting().create();
                            Type menuListType = new TypeToken<List<Cuisine>>() {}.getType();
                            List<Cuisine> menuListFromJson = gsonMenu.fromJson(response, menuListType);
                            
                            if (menuListFromJson != null && !menuListFromJson.isEmpty()) {
                                ListView menuListElement = findViewById(R.id.menuItems);
                                menuAdapter = new MenuAdapter(this, menuListFromJson);
                                menuListElement.setAdapter(menuAdapter);
                                updateOrderSummary();
                            } else {
                                Toast.makeText(this, "Menu is empty", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Failed to load menu", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error loading menu", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void updateOrderSummary() {
        if (menuAdapter == null) return;

        Map<Integer, Integer> quantities = menuAdapter.getQuantities();
        List<Cuisine> menuItems = menuAdapter.getMenuItems();
        
        double baseTotal = 0.0;
        int itemCount = 0;

        for (Cuisine cuisine : menuItems) {
            int quantity = quantities.getOrDefault(cuisine.getId(), 0);
            if (quantity > 0) {
                baseTotal += cuisine.getPrice() * quantity;
                itemCount += quantity;
            }
        }

        // Apply peak hour pricing
        double adjustedTotal = baseTotal * peakMultiplier;
        
        // Apply loyalty discount if checked
        double loyaltyDiscount = 0;
        if (useLoyaltyPointsCheckbox != null && useLoyaltyPointsCheckbox.isChecked() && userLoyaltyPoints > 0) {
            double maxDiscount = userLoyaltyPoints / 100.0;
            loyaltyDiscount = Math.min(maxDiscount, adjustedTotal);
        }
        
        double finalTotal = adjustedTotal - loyaltyDiscount;

        // Update UI
        String totalText = String.format("Total: €%.2f", finalTotal);
        if (loyaltyDiscount > 0) {
            totalText += String.format(" (-€%.2f loyalty)", loyaltyDiscount);
        }
        orderTotalTextView.setText(totalText);
        orderItemsCountTextView.setText(String.format("Items: %d", itemCount));
    }

    public void placeOrder(View view) {
        // Prevent duplicate orders
        if (isOrderInProgress) {
            Toast.makeText(this, "Order already in progress...", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (menuAdapter == null) {
            Toast.makeText(this, "Menu not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<Integer, Integer> quantities = menuAdapter.getQuantities();
        List<Cuisine> menuItems = menuAdapter.getMenuItems();

        // Collect cuisine IDs (with duplicates for quantity > 1)
        List<Integer> cuisineIds = new ArrayList<>();
        for (Cuisine cuisine : menuItems) {
            int quantity = quantities.getOrDefault(cuisine.getId(), 0);
            for (int i = 0; i < quantity; i++) {
                cuisineIds.add(cuisine.getId());
            }
        }

        if (cuisineIds.isEmpty()) {
            Toast.makeText(this, "Please add items to your order", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button and set flag
        isOrderInProgress = true;
        if (placeOrderButton != null) {
            placeOrderButton.setEnabled(false);
            placeOrderButton.setText("Placing Order...");
        }

        // Build order JSON matching our API
        JsonObject orderJson = new JsonObject();
        orderJson.addProperty("buyerId", userId);
        orderJson.addProperty("restaurantId", restaurantId);
        orderJson.addProperty("orderName", "Mobile Order");
        orderJson.addProperty("useLoyaltyPoints", 
                useLoyaltyPointsCheckbox != null && useLoyaltyPointsCheckbox.isChecked());

        // Add cuisine IDs array
        JsonArray cuisineIdsArray = new JsonArray();
        for (Integer id : cuisineIds) {
            cuisineIdsArray.add(id);
        }
        orderJson.add("cuisineIds", cuisineIdsArray);

        String orderData = new Gson().toJson(orderJson);
        System.out.println("Sending order: " + orderData);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPost(CREATE_ORDER_URL, orderData);
                System.out.println("Order response: " + response);
                handler.post(() -> {
                    // Re-enable button
                    isOrderInProgress = false;
                    if (placeOrderButton != null) {
                        placeOrderButton.setEnabled(true);
                        placeOrderButton.setText("Place Order");
                    }
                    
                    if (!response.equals("Error") && !response.isEmpty()) {
                        try {
                            JsonObject result = new Gson().fromJson(response, JsonObject.class);
                            
                            if (result.has("success") && result.get("success").getAsBoolean()) {
                                double finalPrice = result.has("finalPrice") ? result.get("finalPrice").getAsDouble() : 0;
                                int pointsEarned = result.has("loyaltyPointsEarned") ? result.get("loyaltyPointsEarned").getAsInt() : 0;
                                
                                String message = String.format(
                                        "Order placed! Total: €%.2f\nYou earned %d points!",
                                        finalPrice, pointsEarned
                                );
                                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                                
                                // Go back to restaurant list
                                finish();
                            } else {
                                String error = result.has("error") ? result.get("error").getAsString() : "Unknown error";
                                Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            // If we can't parse but got success response, assume it worked
                            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } else {
                        Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    isOrderInProgress = false;
                    if (placeOrderButton != null) {
                        placeOrderButton.setEnabled(true);
                        placeOrderButton.setText("Place Order");
                    }
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onQuantityChanged() {
        updateOrderSummary();
    }
}
