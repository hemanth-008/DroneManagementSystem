package com.smartdrone.tests;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import com.smartdrone.storage.DataStore;
import java.util.HashMap;

public class ConcurrencyTests {
    private static class Booker implements Runnable {
        private final DeliveryService service;
        private final long customer;
        private final long route;
        private String error;

        Booker(DeliveryService service, long customer, long route) {
            this.service = service;
            this.customer = customer;
            this.route = route;
        }

        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    service.book(customer, route, 1 + i % 3 * 3, "Parcel " + i);
                }
            } catch (Exception problem) {
                error = problem.getMessage();
            }
        }
    }

    private static class FlightProbe implements Runnable {
        private final DeliveryService service;
        private boolean collision;
        private boolean finished;

        FlightProbe(DeliveryService service) { this.service = service; }

        public void run() {
            long deadline = System.currentTimeMillis() + 15000;
            try {
                while (System.currentTimeMillis() < deadline) {
                    service.dispatch();
                    Snapshot view = service.snapshot();
                    HashMap<Long, Long> active = new HashMap<Long, Long>();
                    int delivered = 0;
                    for (Delivery delivery : view.deliveries) {
                        if (delivery.getStatus() == DeliveryStatus.ASSIGNED
                                || delivery.getStatus() == DeliveryStatus.IN_TRANSIT
                                || (delivery.getStatus() == DeliveryStatus.DELIVERED
                                    && delivery.getElapsedTicks() < 2 * delivery.getLegTicks())) {
                            if (active.put(delivery.getDroneId(), delivery.getId()) != null) {
                                collision = true;
                            }
                        }
                        if (delivery.getStatus() == DeliveryStatus.DELIVERED) { delivered++; }
                        if (delivery.getStatus() == DeliveryStatus.ASSIGNED) {
                            service.startFlight(delivery.getId());
                        }
                        if (delivery.getStatus() == DeliveryStatus.IN_TRANSIT
                                || (delivery.getStatus() == DeliveryStatus.DELIVERED
                                    && delivery.getElapsedTicks() < 2 * delivery.getLegTicks())) {
                            service.flightTick(delivery.getId());
                        }
                    }
                    boolean available = true;
                    for (Drone drone : view.drones) {
                        if (drone.getStatus() == DroneStatus.CHARGING) { service.chargeTick(drone.getId(), 2.5); }
                        if (drone.getStatus() != DroneStatus.AVAILABLE) { available = false; }
                    }
                    if (delivered == 50 && available) {
                        finished = true;
                        return;
                    }
                    Thread.sleep(1);
                }
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void run() throws Exception {
        DeliveryService service = new DeliveryService(new DataStore(), null, 1);
        long customer = service.registerCustomer("tester", "1234567890");
        long route = service.addRoute("Near", 1);
        service.addDrone("Light", "Light");
        service.addDrone("Medium", "Medium");
        service.addDrone("Heavy", "Heavy");
        Booker[] tasks = new Booker[5];
        Thread[] threads = new Thread[5];
        FlightProbe probe = new FlightProbe(service);
        Thread simulation = new Thread(probe, "test-flight-probe");
        simulation.start();
        for (int i = 0; i < threads.length; i++) {
            tasks[i] = new Booker(service, customer, route);
            threads[i] = new Thread(tasks[i], "booker-" + i);
            threads[i].start();
        }
        boolean booked = true;
        for (int i = 0; i < threads.length; i++) {
            threads[i].join();
            if (tasks[i].error != null) { booked = false; }
        }
        simulation.join(16000);
        if (simulation.isAlive()) { simulation.interrupt(); simulation.join(); }
        TestRunner.check(booked && service.snapshot().deliveries.size() == 50, "50 concurrent bookings");
        TestRunner.check(!probe.collision, "No drone has two active flights");
        TestRunner.check(probe.finished, "All concurrent deliveries finish");
    }
}
