package com.smartdrone.model;

import java.io.Serializable;

public class Delivery implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final long customerId;
    private final long routeId;
    private final String destination;
    private final double distance;
    private final Parcel parcel;
    private final long createdAt;
    private DeliveryStatus status = DeliveryStatus.QUEUED;
    private long droneId;
    private double startingBattery;
    private double outboundCost;
    private double returnCost;
    private int legTicks;
    private int elapsedTicks;

    public Delivery(long id, long customerId, Route route, Parcel parcel) {
        this.id = id;
        this.customerId = customerId;
        this.routeId = route.getId();
        this.destination = route.getDestination();
        this.distance = route.getDistance();
        this.parcel = parcel;
        this.createdAt = System.currentTimeMillis();
    }

    private Delivery(Delivery source) {
        id = source.id;
        customerId = source.customerId;
        routeId = source.routeId;
        destination = source.destination;
        distance = source.distance;
        parcel = source.parcel;
        createdAt = source.createdAt;
        status = source.status;
        droneId = source.droneId;
        startingBattery = source.startingBattery;
        outboundCost = source.outboundCost;
        returnCost = source.returnCost;
        legTicks = source.legTicks;
        elapsedTicks = source.elapsedTicks;
    }

    public Delivery copy() { return new Delivery(this); }
    public long getId() { return id; }
    public long getCustomerId() { return customerId; }
    public long getRouteId() { return routeId; }
    public String getDestination() { return destination; }
    public double getDistance() { return distance; }
    public Parcel getParcel() { return parcel; }
    public long getCreatedAt() { return createdAt; }
    public DeliveryStatus getStatus() { return status; }
    public long getDroneId() { return droneId; }
    public double getStartingBattery() { return startingBattery; }
    public double getOutboundCost() { return outboundCost; }
    public double getReturnCost() { return returnCost; }
    public int getLegTicks() { return legTicks; }
    public int getElapsedTicks() { return elapsedTicks; }
    public void setStatus(DeliveryStatus status) { this.status = status; }

    public void assign(Drone drone, int ticks) {
        droneId = drone.getId();
        startingBattery = drone.getBattery();
        outboundCost = drone.outboundCost(distance, parcel.getWeight());
        returnCost = drone.returnCost(distance);
        legTicks = ticks;
        elapsedTicks = 0;
        status = DeliveryStatus.ASSIGNED;
    }

    public void advanceTick() { elapsedTicks++; }

    public void resetToQueue() {
        status = DeliveryStatus.QUEUED;
        droneId = 0;
        startingBattery = 0;
        outboundCost = 0;
        returnCost = 0;
        legTicks = 0;
        elapsedTicks = 0;
    }

    public boolean isActive() {
        return status == DeliveryStatus.QUEUED || status == DeliveryStatus.ASSIGNED
                || status == DeliveryStatus.IN_TRANSIT;
    }
}
