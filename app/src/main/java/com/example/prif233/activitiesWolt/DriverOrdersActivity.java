package com.example.prif233.activitiesWolt;

import static com.example.prif233.Utils.Constants.DRIVERS_URL;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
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

/**
 * Activity for drivers to see and manage deliveries
 */
public class DriverOrdersActivity extends AppCompatActivity {

    private int driverId;
    private String driverName;
    private ListView ordersListView;
    private TextView titleText;
    private TextView emptyText;
    
    private boolean showingAvailable = true; // Toggle between available and my orders

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_driver_orders);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        driverId = getIntent().getIntExtra("driverId", 0);
        driverName = getIntent().getStringExtra("driverName");

        initializeViews();
        loadAvailableOrders();
    }

    private void initializeViews() {
        ordersListView = findViewById(R.id.driverOrdersList);
        titleText = findViewById(R.id.driverOrdersTitle);
        emptyText = findViewById(R.id.emptyOrdersText);
        
        if (titleText != null) {
            titleText.setText("Available Orders for Pickup");
        }
    }

    public void toggleOrdersView(View view) {
        showingAvailable = !showingAvailable;
        if (showingAvailable) {
            loadAvailableOrders();
            if (titleText != null) titleText.setText("Available Orders for Pickup");
        } else {
            loadMyDeliveries();
            if (titleText != null) titleText.setText("My Active Deliveries");
        }
    }

    private void loadAvailableOrders() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        String url = DRIVERS_URL + "/available-orders";

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(url);
                System.out.println("Available orders response: " + response);
                handler.post(() -> {
                    parseAndDisplayOrders(response, true);
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadMyDeliveries() {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        String url = DRIVERS_URL + "/" + driverId + "/orders";

        executor.execute(() -> {
            try {
                String response = RestOperations.sendGet(url);
                System.out.println("My deliveries response: " + response);
                handler.post(() -> {
                    parseAndDisplayOrders(response, false);
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void parseAndDisplayOrders(String response, boolean isAvailable) {
        try {
            if (!response.equals("Error") && !response.isEmpty() && !response.equals("[]")) {
                GsonBuilder gsonBuilder = new GsonBuilder();
                gsonBuilder.registerTypeAdapter(LocalDate.class, new LocalDateAdapter());
                Gson gson = gsonBuilder.create();

                Type ordersListType = new TypeToken<List<FoodOrder>>() {}.getType();
                List<FoodOrder> ordersList = gson.fromJson(response, ordersListType);

                if (ordersList != null && !ordersList.isEmpty()) {
                    DriverOrdersAdapter adapter = new DriverOrdersAdapter(this, ordersList, isAvailable);
                    ordersListView.setAdapter(adapter);
                    
                    if (emptyText != null) emptyText.setVisibility(View.GONE);
                    ordersListView.setVisibility(View.VISIBLE);

                    ordersListView.setOnItemClickListener((parent, view, position, id) -> {
                        FoodOrder order = ordersList.get(position);
                        if (isAvailable) {
                            showPickupDialog(order);
                        } else {
                            showDeliveryDialog(order);
                        }
                    });
                } else {
                    showEmptyState(isAvailable);
                }
            } else {
                showEmptyState(isAvailable);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error parsing orders", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmptyState(boolean isAvailable) {
        ordersListView.setAdapter(null);
        if (emptyText != null) {
            emptyText.setVisibility(View.VISIBLE);
            emptyText.setText(isAvailable ? 
                "No orders available for pickup" : 
                "No active deliveries");
        }
    }

    private void showPickupDialog(FoodOrder order) {
        new AlertDialog.Builder(this)
            .setTitle("Pickup Order #" + order.getId())
            .setMessage("Restaurant: " + (order.getRestaurantName() != null ? order.getRestaurantName() : "Unknown") +
                       "\nPrice: €" + String.format("%.2f", order.getPrice()) +
                       "\n\nDo you want to pick up this order?")
            .setPositiveButton("Pick Up", (dialog, which) -> {
                pickupOrder(order.getId());
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showDeliveryDialog(FoodOrder order) {
        String status = order.getOrderStatus() != null ? order.getOrderStatus().getDisplayName() : "Unknown";
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle("Order #" + order.getId())
            .setMessage("Status: " + status +
                       "\nPrice: €" + String.format("%.2f", order.getPrice()));

        if (order.getOrderStatus() != null && 
            order.getOrderStatus().name().equals("IN_DELIVERY")) {
            builder.setPositiveButton("Mark Delivered", (dialog, which) -> {
                deliverOrder(order.getId());
            });
        }
        
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void pickupOrder(int orderId) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        String url = DRIVERS_URL + "/" + driverId + "/pickup/" + orderId;

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPut(url, "{}");
                System.out.println("Pickup response: " + response);
                handler.post(() -> {
                    if (!response.equals("Error")) {
                        Toast.makeText(this, "Order picked up! Now delivering...", Toast.LENGTH_SHORT).show();
                        loadAvailableOrders(); // Refresh list
                    } else {
                        Toast.makeText(this, "Failed to pick up order", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void deliverOrder(int orderId) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        String url = DRIVERS_URL + "/" + driverId + "/deliver/" + orderId;

        executor.execute(() -> {
            try {
                String response = RestOperations.sendPut(url, "{}");
                System.out.println("Deliver response: " + response);
                handler.post(() -> {
                    if (!response.equals("Error")) {
                        Toast.makeText(this, "Order delivered!", Toast.LENGTH_SHORT).show();
                        loadMyDeliveries(); // Refresh list
                    } else {
                        Toast.makeText(this, "Failed to mark as delivered", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> {
                    Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
