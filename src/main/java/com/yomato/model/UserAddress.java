
package com.yomato.model;

public class UserAddress {

    private int addressId;
    private int userId;
    private String addressType;
    private String fullAddress;
    private String city;
    private String state;
    private String pincode;
    private boolean isDefault;

    public UserAddress() {
    }

    public UserAddress(int addressId, int userId, String addressType,
            String fullAddress, String city, String state,
            String pincode, boolean isDefault) {
        this.addressId = addressId;
        this.userId = userId;
        this.addressType = addressType;
        this.fullAddress = fullAddress;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.isDefault = isDefault;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAddressType() {
        return addressType;
    }

    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
}
