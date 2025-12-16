package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.GET_ALL_RESTAURANTS_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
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
import com.example.prif233.model.BasicUser;
import com.example.prif233.model.Driver;
import com.example.prif233.model.Restaurant;
import com.example.prif233.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class WoltRestaurants extends AppCompatActivity {

    private User currentUser;
    private boolean isDriver = false;
    private TextView welcomeText;
    private TextView loyaltyPointsText;
    private ListView restaurantListView;
    private Button historyButton;
    private Button infoButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_wolt_restaurants);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();

        // Parse user from login response
        Intent intent = getIntent();
        String userInfo = intent.getStringExtra("userJsonObject");

        parseUser(userInfo);
        setupUI();
    }

    private void initializeViews() {
        welcomeText = findViewById(R.id.welcomeText);
        loyaltyPointsText = findViewById(R.id.loyaltyPointsText);
        restaurantListView = findViewById(R.id.restaurantList);
        historyButton = findViewById(R.id.button3);
        infoButton = findViewById(R.id.button4);
    }

    private void parseUser(String userInfo) {
        if (userInfo == null || userInfo.isEmpty()) {
            Toast.makeText(this, "Error: No user data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            GsonBuilder builder = new GsonBuilder();
            builder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
            Gson gson = builder.create();

            // First parse as JsonObject to check fields
            JsonObject jsonObj = gson.fromJson(userInfo, JsonObject.class);
            
            System.out.println("User JSON: " + userInfo);
            
            // Check for driver-specific fields
            boolean hasLicence = jsonObj.has("licence") && !jsonObj.get("licence").isJsonNull() 
                    && !jsonObj.get("licence").getAsString().isEmpty();
            boolean hasVehicleType = jsonObj.has("vehicleType") && !jsonObj.get("vehicleType").isJsonNull();
            
            System.out.println("Has licence: " + hasLicence + ", Has vehicleType: " + hasVehicleType);
            
            if (hasLicence || hasVehicleType) {
                // It's a driver
                currentUser = gson.fromJson(userInfo, Driver.class);
                isDriver = true;
                System.out.println("Parsed as DRIVER");
            } else {
                // It's a BasicUser (client)
                currentUser = gson.fromJson(userInfo, BasicUser.class);
                isDriver = false;
                System.out.println("Parsed as CLIENT");
            }
            
            System.out.println("Logged in as: " + currentUser.getName() + " | Driver: " + isDriver + " | ID: " + currentUser.getId());
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing user data", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupUI() {
        if (currentUser == null) return;

        // Set welcome text
        if (welcomeText != null) {
            String welcome = "Welcome, " + currentUser.getName() + "!";
            if (isDriver) {
                welcome += " 🚗";
            }
            welcomeText.setText(welcome);
        }

        // Show loyalty points
        if (loyaltyPointsText != null) {
            if (isDriver) {
                loyaltyPointsText.setText("🚗 Driver Mode");
                loyaltyPointsText.setBackgroundColor(getResources().getColor(android.R.color.holo_orange_dark));
            } else {
                loyaltyPointsText.setText("🎁 " + currentUser.getLoyaltyPoints() + " points");
            }
        }

        if (isDriver) {
            // DRIVER VIEW
            setupDriverView();
        } else {
            // CLIENT VIEW
            setupClientView();
        }
    }

    private void setupClientView() {
        // Show restaurant list for clients
        if (historyButton != null) {
            historyButton.setText("My Orders");
        }
        if (infoButton != null) {
            infoButton.setText("My Info");
        }
        
        loadRestaurants();
    }

    private void setupDriverView() {
        // Change button texts for drivers
        if (historyButton != null) {
            historyButton.setText("My Deliveries");
            // Override the click listener for drivers
            historyButton.setOnClickListener(v -> {
                Intent intent = new Intent(WoltRestaurants.this, DriverOrdersActivity.class);
                intent.putExtra("driverId", currentUser.getId());
                intent.putExtra("driverName", currentUser.getName());
                intent.putExtra("showMyDeliveries", true);
                startActivity(intent);
            });
        }
        
        if (infoButton != null) {
            infoButton.setText("Available Orders");
            // Override the click listener for drivers
            infoButton.setOnClickListener(v -> {
                Intent intent = new Intent(WoltRestaurants.this, DriverOrdersActivity.class);
                intent.putExtra("driverId", currentUser.getId());
                intent.putExtra("driverName", currentUser.getName());
                intent.putExtra("showMyDeliveries", false);
                startActivity(intent);
            });
        }

        // Hide restaurant list for drivers, show a message instead
        if (restaurantListView != null) {
            // You could show driver stats or a welcome message here
            // For now, we'll leave it empty or you can add a driver-specific view
        }
        
        Toast.makeText(this, "Driver mode: Use buttons below to manage deliveries", Toast.LENGTH_LONG).show();
    }

    private void loadRestaurants() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(GET_ALL_RESTAURANTS_URL);
                System.out.println("Restaurants response: " + response);
                handler.post(() -> {
                    try {
                        if (!response.equals("Error") && !response.isEmpty()) {
                            GsonBuilder gsonBuilder = new GsonBuilder();
                            gsonBuilder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
                            Gson gsonRestaurants = gsonBuilder.setPrettyPrinting().create();
                            Type restaurantListType = new TypeToken<List<Restaurant>>() {}.getType();
                            List<Restaurant> restaurantList = gsonRestaurants.fromJson(response, restaurantListType);

                            if (restaurantList != null && !restaurantList.isEmpty()) {
                                RestaurantAdapter adapter = new RestaurantAdapter(this, restaurantList);
                                restaurantListView.setAdapter(adapter);

                                restaurantListView.setOnItemClickListener((parent, view, position, id) -> {
                                    Restaurant selectedRestaurant = restaurantList.get(position);
                                    Intent intentMenu = new Intent(WoltRestaurants.this, MenuActivity.class);
                                    intentMenu.putExtra("restaurantId", selectedRestaurant.getId());
                                    intentMenu.putExtra("userId", currentUser.getId());
                                    intentMenu.putExtra("loyaltyPoints", currentUser.getLoyaltyPoints());
                                    startActivity(intentMenu);
                                });
                            } else {
                                Toast.makeText(this, "No restaurants available", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Failed to load restaurants", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error loading restaurants", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // These are called via XML onClick - we override them for drivers in setupDriverView()
    public void viewPurchaseHistory(View view) {
        // This only gets called for clients now (drivers have their own listener)
        Intent intent = new Intent(WoltRestaurants.this, MyOrders.class);
        intent.putExtra("id", currentUser.getId());
        intent.putExtra("isDriver", isDriver);
        startActivity(intent);
    }

    public void viewMyAccount(View view) {
        // This only gets called for clients now (drivers have their own listener)
        Toast.makeText(this, "Account settings coming soon!", Toast.LENGTH_SHORT).show();
    }
}
