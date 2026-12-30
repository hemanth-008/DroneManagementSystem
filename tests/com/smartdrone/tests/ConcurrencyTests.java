package com.smartdrone.tests;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import com.smartdrone.service.Simulation;
import com.smartdrone.service.SimulationConfig;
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
                    }
                    boolean available = true;
                    for (Drone drone : view.drones) {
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
        DataStore store = new DataStore();
        DeliveryService service = new DeliveryService(store, null, 1);
        long customer = service.registerCustomer("tester", "1234567890");
        long route = service.addRoute("Near", 1);
        service.addDrone("Light", "Light");
        service.addDrone("Medium", "Medium");
        service.addDrone("Heavy", "Heavy");
        Simulation simulationEngine = new Simulation(store, service, new SimulationConfig(1, 1, 100));
        simulationEngine.start();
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
        simulationEngine.stop();
        TestRunner.check(booked && service.snapshot().deliveries.size() == 50, "50 concurrent bookings");
        TestRunner.check(!probe.collision, "No drone has two active flights");
        TestRunner.check(probe.finished, "All concurrent deliveries finish");
        checkAutomaticQueue();
    }

    private static void checkAutomaticQueue() throws Exception {
        DataStore store = new DataStore();
        DeliveryService service = new DeliveryService(store, null, 1);
        long customer = service.registerCustomer("queueuser", "1234567890");
        long route = service.addRoute("Near", 1);
        service.addDrone("Heavy", "Heavy");
        long first = service.book(customer, route, 8, "First");
        long second = service.book(customer, route, 8, "Second");
        service.dispatch();
        TestRunner.check(ServiceTests.delivery(service, second).getStatus() == DeliveryStatus.QUEUED,
                "Second heavy waits for the drone");
        Simulation simulation = new Simulation(store, service, new SimulationConfig(2, 1, 100));
        simulation.start();
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline
                && ServiceTests.delivery(service, second).getStatus() != DeliveryStatus.DELIVERED) {
            Thread.sleep(5);
        }
        TestRunner.check(ServiceTests.delivery(service, first).getStatus() == DeliveryStatus.DELIVERED
                && ServiceTests.delivery(service, second).getStatus() == DeliveryStatus.DELIVERED,
                "Queued heavy is assigned automatically");
        simulation.stop();
    }
}
