package com.smartdrone.storage;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.Route;
import com.smartdrone.model.User;
import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private final HashMap<Long, User> users = new HashMap<Long, User>();
    private final HashMap<Long, Drone> drones = new HashMap<Long, Drone>();
    private final HashMap<Long, Route> routes = new HashMap<Long, Route>();
    private final HashMap<Long, Delivery> deliveries = new HashMap<Long, Delivery>();
    private final LinkedList<Long> queue = new LinkedList<Long>();
    private long nextId = 1;
    private transient boolean dispatchPaused;

    private void requireLock() {
        if (!Thread.holdsLock(this)) {
            throw new IllegalStateException("The data store must be locked.");
        }
    }

    public HashMap<Long, User> users() { requireLock(); return users; }
    public HashMap<Long, Drone> drones() { requireLock(); return drones; }
    public HashMap<Long, Route> routes() { requireLock(); return routes; }
    public HashMap<Long, Delivery> deliveries() { requireLock(); return deliveries; }
    public Queue<Long> queue() { requireLock(); return queue; }
    public long nextId() { requireLock(); return nextId++; }
    public boolean isDispatchPaused() { requireLock(); return dispatchPaused; }
    public void setDispatchPaused(boolean paused) { requireLock(); dispatchPaused = paused; }
}
