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

public class MyOrdersAdapter extends ArrayAdapter<FoodOrder> {

    public MyOrdersAdapter(@NonNull Context context, @NonNull List<FoodOrder> orders) {
        super(context, 0, orders);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_order, parent, false);
        }

        FoodOrder order = getItem(position);

        TextView restaurantLabel = view.findViewById(R.id.orderRestaurant);
        TextView orderTitle = view.findViewById(R.id.orderTitle);
        TextView orderPrice = view.findViewById(R.id.orderPrice);
        TextView orderStatus = view.findViewById(R.id.orderStatus);
        TextView orderDate = view.findViewById(R.id.orderDate);

        if (order != null) {
            // Restaurant name
            String restaurantName = order.getRestaurantName();
            if (restaurantName != null && !restaurantName.isEmpty()) {
                restaurantLabel.setText(restaurantName);
            } else {
                restaurantLabel.setText(order.getName() != null ? order.getName() : "Order");
            }

            // Order ID
            orderTitle.setText("Order #" + order.getId());

            // Price
            if (order.getPrice() != null) {
                orderPrice.setText(String.format("€%.2f", order.getPrice()));
            } else {
                orderPrice.setText("Price: N/A");
            }

            // Status with color
            if (orderStatus != null) {
                OrderStatus status = order.getOrderStatus();
                if (status != null) {
                    orderStatus.setText(status.getDisplayName());
                    orderStatus.setVisibility(View.VISIBLE);
                    
                    // Set color based on status
                    int color;
                    switch (status) {
                        case PENDING:
                            color = android.R.color.holo_orange_dark;
                            break;
                        case SEEN_BY_STAFF:
                            color = android.R.color.holo_blue_dark;
                            break;
                        case IN_DELIVERY:
                            color = android.R.color.holo_purple;
                            break;
                        case DELIVERED:
                            color = android.R.color.holo_green_dark;
                            break;
                        case COMPLETED:
                            color = android.R.color.darker_gray;
                            break;
                        default:
                            color = android.R.color.black;
                    }
                    orderStatus.setTextColor(getContext().getResources().getColor(color));
                } else {
                    orderStatus.setVisibility(View.GONE);
                }
            }

            // Date
            if (orderDate != null) {
                if (order.getDateCreated() != null) {
                    orderDate.setText(order.getDateCreated().toString());
                    orderDate.setVisibility(View.VISIBLE);
                } else {
                    orderDate.setVisibility(View.GONE);
                }
            }
        }

        return view;
    }
}
