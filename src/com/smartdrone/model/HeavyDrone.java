package com.smartdrone.model;

public class HeavyDrone extends Drone {
    private static final long serialVersionUID = 1L;
    public HeavyDrone(long id, String name) { super(id, name); }
    public double getCapacity() { return 10; }
    public double getDrain() { return 6; }
    public Drone newCopy() { return new HeavyDrone(getId(), getName()); }
}
