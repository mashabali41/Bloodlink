package com.bloodlink.app.model;

import com.google.firebase.firestore.DocumentId;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a blood bank or hospital blood center stored under "bloodBanks/{id}".
 */
public class BloodBank {

    @DocumentId
    private String id;
    private String name;
    private String city;
    private String phone;
    private double lat;
    private double lng;
    private Map<String, Integer> stock;

    public BloodBank() {
        // Required empty constructor for Firestore deserialization
        this.stock = new HashMap<>();
    }

    public BloodBank(String id, String name, String city, String phone,
                     double lat, double lng, Map<String, Integer> stock) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.phone = phone;
        this.lat = lat;
        this.lng = lng;
        this.stock = stock != null ? stock : new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public Map<String, Integer> getStock() {
        return stock;
    }

    public void setStock(Map<String, Integer> stock) {
        this.stock = stock != null ? stock : new HashMap<>();
    }
}
