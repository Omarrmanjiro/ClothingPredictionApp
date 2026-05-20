package com.emsi.clothing_prediction_app.domain.model;

public class ProductInfo {
    private String name;
    private String imageUrl;
    private double price;
    private float distance;
    private String productUrl;
    private String brand;

    public ProductInfo(String name, String imageUrl, double price, float distance, String productUrl, String brand) {
        this.name = name;
        this.imageUrl = imageUrl;
        this.price = price;
        this.distance = distance;
        this.productUrl = productUrl;
        this.brand = brand;
    }

    public String getName() { return name; }
    public String getImageUrl() { return imageUrl; }
    public double getPrice() { return price; }
    public float getDistance() { return distance; }
    public String getProductUrl() { return productUrl; }
    public String getBrand() { return brand; }
}
