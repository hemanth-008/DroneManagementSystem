package com.smartdrone.service;

import com.smartdrone.storage.DataStore;
import java.util.ArrayList;

public class Simulation implements Runnable {
    private final DataStore store;
    private final DeliveryService service;
    private final SimulationConfig config;
    private boolean running;
    private Thread dispatcher;

    public Simulation(DataStore store, DeliveryService service, SimulationConfig config) {
        this.store = store;
        this.service = service;
        this.config = config;
    }

    public void start() {
        synchronized (store) {
            if (dispatcher != null) { return; }
            running = true;
            dispatcher = new Thread(this, "delivery-dispatcher");
            dispatcher.setDaemon(true);
            dispatcher.start();
        }
    }

    public void stop() {
        synchronized (store) {
            running = false;
            store.notifyAll();
        }
    }

    public void run() {
        synchronized (store) {
            try {
                while (running) {
                    service.dispatch();
                    ArrayList<Long> assigned = service.assignedIds();
                    for (Long id : assigned) {
                        long droneId = service.droneForDelivery(id);
                        if (service.startFlight(id)) {
                            Thread flight = new Thread(new Flight(id, droneId), "delivery-" + id);
                            flight.setDaemon(true);
                            flight.start();
                        }
                    }
                    store.wait();
                }
            } catch (InterruptedException error) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    private class Flight implements Runnable {
        private final long deliveryId;
        private final long droneId;

        Flight(long deliveryId, long droneId) {
            this.deliveryId = deliveryId;
            this.droneId = droneId;
        }

        public void run() {
            try {
                boolean flying = true;
                while (flying) {
                    Thread.sleep(config.getTickMillis());
                    synchronized (store) {
                        if (!running) { return; }
                        flying = service.flightTick(deliveryId);
                    }
                }
                boolean charging = true;
                while (charging) {
                    Thread.sleep(config.getTickMillis());
                    synchronized (store) {
                        if (!running) { return; }
                        charging = service.chargeTick(droneId, config.getChargePerTick());
                    }
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
