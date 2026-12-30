package com.smartdrone.model;

import java.io.Serializable;

public class Route implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private String destination;
    private double distance;

    public Route(long id, String destination, double distance) {
        this.id = id;
        this.destination = destination;
        this.distance = distance;
    }

    public long getId() { return id; }
    public String getDestination() { return destination; }
    public double getDistance() { return distance; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setDistance(double distance) { this.distance = distance; }
    public Route copy() { return new Route(id, destination, distance); }
    public String toString() { return destination + " (" + distance + " km)"; }
}
