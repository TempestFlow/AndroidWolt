package com.example.prif233.model;

import java.time.LocalDate;
import java.util.List;

public class FoodOrder {
    private int id;
    private String name;
    private Double price;
    private OrderStatus orderStatus;
    private LocalDate dateCreated;
    private LocalDate dateUpdated;
    
    // Relationships (simplified for Android - just IDs or basic info)
    private int buyerId;
    private String buyerName;
    private int restaurantId;
    private String restaurantName;
    private Integer driverId;
    private String driverName;
    
    // For order details
    private List<Cuisine> cuisineList;

    public FoodOrder() {
    }

    public FoodOrder(int id, String name, Double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; }

    public LocalDate getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDate dateCreated) { this.dateCreated = dateCreated; }

    public LocalDate getDateUpdated() { return dateUpdated; }
    public void setDateUpdated(LocalDate dateUpdated) { this.dateUpdated = dateUpdated; }

    public int getBuyerId() { return buyerId; }
    public void setBuyerId(int buyerId) { this.buyerId = buyerId; }

    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public Integer getDriverId() { return driverId; }
    public void setDriverId(Integer driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public List<Cuisine> getCuisineList() { return cuisineList; }
    public void setCuisineList(List<Cuisine> cuisineList) { this.cuisineList = cuisineList; }
    
    public String getStatusDisplayName() {
        return orderStatus != null ? orderStatus.getDisplayName() : "Unknown";
    }
}
