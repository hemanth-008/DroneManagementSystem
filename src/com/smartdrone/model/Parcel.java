package com.smartdrone.model;

import java.io.Serializable;

public class Parcel implements Serializable {
    private static final long serialVersionUID = 1L;
    private final double weight;
    private final String description;

    public Parcel(double weight, String description) {
        this.weight = weight;
        this.description = description;
    }

    public double getWeight() { return weight; }
    public String getDescription() { return description; }
}
