
package com.yomato.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Restaurant {

    private int restaurantId;
    private String restaurantName;
    private String description;
    private String imageUrl;
    private String address;
    private String city;
    private BigDecimal rating;
    private String deliveryTime;
    private String status;
    private Timestamp createdAt;

    public Restaurant() {
    }

    public Restaurant(int restaurantId, String restaurantName,
            String description, String imageUrl, String address,
            String city, BigDecimal rating, String deliveryTime,
            String status, Timestamp createdAt) {
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.description = description;
        this.imageUrl = imageUrl;
        this.address = address;
        this.city = city;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
