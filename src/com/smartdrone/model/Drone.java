package com.smartdrone.model;

import java.io.Serializable;

public abstract class Drone implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private String name;
    private double battery = 100;
    private DroneStatus status = DroneStatus.AVAILABLE;
    private long deliveryId;

    protected Drone(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract double getCapacity();
    public abstract double getDrain();
    public abstract Drone newCopy();
    public long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getBattery() { return battery; }
    public void setBattery(double battery) { this.battery = Math.max(0, Math.min(100, battery)); }
    public DroneStatus getStatus() { return status; }
    public void setStatus(DroneStatus status) { this.status = status; }
    public long getDeliveryId() { return deliveryId; }
    public void setDeliveryId(long deliveryId) { this.deliveryId = deliveryId; }

    public double outboundCost(double km, double weight) {
        return km * getDrain() * (1 + 0.5 * weight / getCapacity());
    }

    public double returnCost(double km) { return km * getDrain(); }

    public Drone copy() {
        Drone result = newCopy();
        result.setName(name);
        result.setBattery(battery);
        result.setStatus(status);
        result.setDeliveryId(deliveryId);
        return result;
    }

    public String toString() { return name; }
}
