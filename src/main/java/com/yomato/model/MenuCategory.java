
package com.yomato.model;

public class MenuCategory {

    private int categoryId;
    private int restaurantId;
    private String categoryName;

    public MenuCategory() {
    }

    public MenuCategory(int categoryId, int restaurantId,
            String categoryName) {
        this.categoryId = categoryId;
        this.restaurantId = restaurantId;
        this.categoryName = categoryName;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
