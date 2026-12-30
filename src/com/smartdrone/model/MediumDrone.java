package com.smartdrone.model;

public class MediumDrone extends Drone {
    private static final long serialVersionUID = 1L;
    public MediumDrone(long id, String name) { super(id, name); }
    public double getCapacity() { return 5; }
    public double getDrain() { return 5; }
    public Drone newCopy() { return new MediumDrone(getId(), getName()); }
}
