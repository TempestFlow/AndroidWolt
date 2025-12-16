package com.example.prif233.activitiesWolt;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.prif233.R;
import com.example.prif233.model.FoodOrder;
import com.example.prif233.model.OrderStatus;

import java.util.List;

public class DriverOrdersAdapter extends ArrayAdapter<FoodOrder> {

    private boolean isAvailableOrders;

    public DriverOrdersAdapter(@NonNull Context context, @NonNull List<FoodOrder> orders, boolean isAvailableOrders) {
        super(context, 0, orders);
        this.isAvailableOrders = isAvailableOrders;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_driver_order, parent, false);
        }

        FoodOrder order = getItem(position);

        TextView orderIdText = view.findViewById(R.id.driverOrderId);
        TextView restaurantText = view.findViewById(R.id.driverOrderRestaurant);
        TextView priceText = view.findViewById(R.id.driverOrderPrice);
        TextView statusText = view.findViewById(R.id.driverOrderStatus);
        TextView actionHint = view.findViewById(R.id.driverOrderAction);

        if (order != null) {
            // Order ID
            orderIdText.setText("Order #" + order.getId());

            // Restaurant
            String restaurant = order.getRestaurantName();
            if (restaurant != null && !restaurant.isEmpty()) {
                restaurantText.setText("📍 " + restaurant);
            } else {
                restaurantText.setText("📍 Restaurant");
            }

            // Price
            if (order.getPrice() != null) {
                priceText.setText(String.format("€%.2f", order.getPrice()));
            } else {
                priceText.setText("€0.00");
            }

            // Status
            OrderStatus status = order.getOrderStatus();
            if (status != null) {
                statusText.setText(status.getDisplayName());
                
                // Color based on status
                int color;
                switch (status) {
                    case SEEN_BY_STAFF:
                        color = android.R.color.holo_blue_dark;
                        break;
                    case IN_DELIVERY:
                        color = android.R.color.holo_orange_dark;
                        break;
                    case DELIVERED:
                        color = android.R.color.holo_green_dark;
                        break;
                    default:
                        color = android.R.color.darker_gray;
                }
                statusText.setTextColor(getContext().getResources().getColor(color));
            }

            // Action hint
            if (actionHint != null) {
                if (isAvailableOrders) {
                    actionHint.setText("Tap to pick up →");
                    actionHint.setTextColor(getContext().getResources().getColor(android.R.color.holo_green_dark));
                } else if (status == OrderStatus.IN_DELIVERY) {
                    actionHint.setText("Tap to mark delivered →");
                    actionHint.setTextColor(getContext().getResources().getColor(android.R.color.holo_blue_dark));
                } else {
                    actionHint.setText("Completed");
                    actionHint.setTextColor(getContext().getResources().getColor(android.R.color.darker_gray));
                }
            }
        }

        return view;
    }
}
