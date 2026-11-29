package com.example.agenfree;

public class SearchServiceItem {
    private final String name;
    private final String location;
    private final String price;
    private final int imageRes;

    public SearchServiceItem(String name, String location, String price, int imageRes) {
        this.name = name;
        this.location = location;
        this.price = price;
        this.imageRes = imageRes;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getPrice() {
        return price;
    }

    public int getImageRes() {
        return imageRes;
    }
}
