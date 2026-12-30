package com.smartdrone.service;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.Route;
import com.smartdrone.model.User;
import java.util.ArrayList;

public class Snapshot {
    public boolean dispatchPaused;
    public final ArrayList<User> users = new ArrayList<User>();
    public final ArrayList<Drone> drones = new ArrayList<Drone>();
    public final ArrayList<Route> routes = new ArrayList<Route>();
    public final ArrayList<Delivery> deliveries = new ArrayList<Delivery>();
}
