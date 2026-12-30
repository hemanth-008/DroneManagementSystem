package com.smartdrone.model;

public class LightDrone extends Drone {
    private static final long serialVersionUID = 1L;
    public LightDrone(long id, String name) { super(id, name); }
    public double getCapacity() { return 2; }
    public double getDrain() { return 4; }
    public Drone newCopy() { return new LightDrone(getId(), getName()); }
}
