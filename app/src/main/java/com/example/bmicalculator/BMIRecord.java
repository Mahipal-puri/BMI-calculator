package com.example.bmicalculator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BMIRecord {
    private double height;
    private double weight;
    private double bmi;
    private String category;
    private String date;

    public BMIRecord(double height, double weight, double bmi, String category) {
        this.height = height;
        this.weight = weight;
        this.bmi = bmi;
        this.category = category;
        this.date = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(new Date());
    }

    // Constructor for loading from SharedPreferences
    public BMIRecord(double height, double weight, double bmi, String category, String date) {
        this.height = height;
        this.weight = weight;
        this.bmi = bmi;
        this.category = category;
        this.date = date;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }

    public double getBmi() {
        return bmi;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    // Convert to string for storage
    public String toString() {
        return height + "," + weight + "," + bmi + "," + category + "," + date;
    }

    // Parse from string
    public static BMIRecord fromString(String str) {
        String[] parts = str.split(",", 5);
        if (parts.length == 5) {
            return new BMIRecord(
                    Double.parseDouble(parts[0]),
                    Double.parseDouble(parts[1]),
                    Double.parseDouble(parts[2]),
                    parts[3],
                    parts[4]
            );
        }
        return null;
    }
}