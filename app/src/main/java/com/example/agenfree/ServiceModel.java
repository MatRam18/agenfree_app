package com.example.agenfree;

import java.io.Serializable;

public class ServiceModel implements Serializable {
    private String title;
    private String score;
    private String reviews;
    private String description;
    private String days;
    private String hours;
    private String price;

    public ServiceModel(String title, String score, String reviews, String description, String days, String hours, String price) {
        this.title = title;
        this.score = score;
        this.reviews = reviews;
        this.description = description;
        this.days = days;
        this.hours = hours;
        this.price = price;
    }

    public String getTitle() { return title; }
    public String getScore() { return score; }
    public String getReviews() { return reviews; }
    public String getDescription() { return description; }
    public String getDays() { return days; }
    public String getHours() { return hours; }
    public String getPrice() { return price; }
}
