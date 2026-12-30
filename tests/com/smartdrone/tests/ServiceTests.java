package com.smartdrone.tests;

import com.smartdrone.exception.DuplicateUserException;
import com.smartdrone.exception.InvalidInputException;
import com.smartdrone.exception.InvalidOperationException;
import com.smartdrone.exception.OutOfRangeException;
import com.smartdrone.exception.OverweightException;
import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.LightDrone;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.InputValues;
import com.smartdrone.storage.DataStore;

public class ServiceTests {
    public static Delivery delivery(DeliveryService service, long id) {
        for (Delivery delivery : service.snapshot().deliveries) {
            if (delivery.getId() == id) { return delivery; }
        }
        return null;
    }

    public static Drone drone(DeliveryService service, long id) {
        for (Drone drone : service.snapshot().drones) {
            if (drone.getId() == id) { return drone; }
        }
        return null;
    }

    public static void run() throws Exception {
        Drone light = new LightDrone(1, "Light");
        TestRunner.check(light.getCapacity() == 2, "Light capacity");
        TestRunner.check(light.outboundCost(5, 1) + light.returnCost(5) == 45,
                "Light 1 kg 5 km costs 45 percent before reserve");
        String[] invalid = {"", " ", "-2", "0", "abc", "NaN", "Infinity"};
        for (String value : invalid) {
            try {
                InputValues.positiveNumber(value, "Weight");
                TestRunner.check(false, "Reject number: " + value);
            } catch (InvalidInputException expected) {
                TestRunner.check(true, "Reject number: " + value);
            }
        }
        DeliveryService service = new DeliveryService(new DataStore(), null, 6);
        long customer = service.registerCustomer("demo", "1234567890");
        try {
            service.registerCustomer("DEMO", "1234567890");
            TestRunner.check(false, "Duplicate username rejected");
        } catch (DuplicateUserException expected) {
            TestRunner.check(true, "Duplicate username rejected");
        }
        long lightId = service.addDrone("Light", "Light");
        long mediumId = service.addDrone("Medium", "Medium");
        long heavyId = service.addDrone("Heavy", "Heavy");
        long route = service.addRoute("Test", 5);
        long far = service.addRoute("Far", 6);
        try {
            service.book(customer, route, 11, "Parcel");
            TestRunner.check(false, "Overweight rejected");
        } catch (OverweightException expected) {
            TestRunner.check(true, "Overweight rejected");
        }
        try {
            service.book(customer, far, 10, "Parcel");
            TestRunner.check(false, "Out of range rejected");
        } catch (OutOfRangeException expected) {
            TestRunner.check(true, "Out of range rejected");
        }
        long first = service.book(customer, route, 1, "Small");
        long second = service.book(customer, route, 4, "Medium");
        long third = service.book(customer, route, 8, "Heavy");
        long fourth = service.book(customer, route, 8, "Waiting");
        service.dispatch();
        TestRunner.check(delivery(service, first).getDroneId() == lightId, "1 kg picks Light");
        TestRunner.check(delivery(service, second).getDroneId() == mediumId, "4 kg picks Medium");
        TestRunner.check(delivery(service, third).getDroneId() == heavyId, "8 kg picks Heavy");
        TestRunner.check(delivery(service, fourth).getStatus() == DeliveryStatus.QUEUED,
                "Second heavy waits");
        try {
            service.cancel(customer, first);
            TestRunner.check(false, "Assigned delivery cannot be cancelled");
        } catch (InvalidOperationException expected) {
            TestRunner.check(true, "Assigned delivery cannot be cancelled");
        }
        service.cancel(customer, fourth);
        TestRunner.check(delivery(service, fourth).getStatus() == DeliveryStatus.CANCELLED, "Queued cancel");
        try {
            service.setMaintenance(heavyId, true);
            TestRunner.check(false, "Busy maintenance rejected");
        } catch (InvalidOperationException expected) {
            TestRunner.check(true, "Busy maintenance rejected");
        }
        try {
            service.deleteRoute(route);
            TestRunner.check(false, "Active route deletion rejected");
        } catch (InvalidOperationException expected) {
            TestRunner.check(true, "Active route deletion rejected");
        }
        service.startFlight(third);
        int leg = delivery(service, third).getLegTicks();
        for (int i = 0; i < leg; i++) { service.flightTick(third); }
        TestRunner.check(delivery(service, third).getStatus() == DeliveryStatus.DELIVERED,
                "Delivered at destination");
        TestRunner.check(drone(service, heavyId).getStatus() == DroneStatus.BUSY, "Drone busy on return");
        for (int i = 0; i < leg; i++) { service.flightTick(third); }
        TestRunner.check(drone(service, heavyId).getStatus() == DroneStatus.CHARGING, "Charges after return");
        while (service.chargeTick(heavyId, 2.5)) { }
        service.setMaintenance(heavyId, true);
        long waiting = service.book(customer, route, 1, "Maintenance check");
        service.dispatch();
        TestRunner.check(delivery(service, waiting).getDroneId() != heavyId, "Maintenance never assigned");
        checkQueueOrderAndManualAssignment();
    }

    private static void checkQueueOrderAndManualAssignment() throws Exception {
        DataStore store = new DataStore();
        DeliveryService service = new DeliveryService(store, null, 1);
        long customer = service.registerCustomer("fairuser", "1234567890");
        long route = service.addRoute("Near", 1);
        long heavy = service.addDrone("Heavy", "Heavy");
        long lightOne = service.addDrone("Light one", "Light");
        long lightTwo = service.addDrone("Light two", "Light");
        synchronized (store) {
            store.drones().get(lightOne).setBattery(80);
        }
        service.book(customer, route, 8, "First heavy");
        service.dispatch();
        long waiting = service.book(customer, route, 8, "Waiting heavy");
        long small = service.book(customer, route, 1, "Small");
        service.dispatch();
        TestRunner.check(delivery(service, waiting).getStatus() == DeliveryStatus.QUEUED
                && delivery(service, small).getDroneId() == lightTwo,
                "Heavy queue entry does not block lighter work; highest battery wins");
        long manual = service.book(customer, route, 1, "Manual");
        service.setDispatchPaused(true);
        service.dispatch();
        TestRunner.check(delivery(service, manual).getStatus() == DeliveryStatus.QUEUED,
                "Pause keeps work queued for manual assignment");
        service.manualAssign(manual, lightOne);
        service.setDispatchPaused(false);
        TestRunner.check(delivery(service, manual).getDroneId() == lightOne, "Manual assignment");
        TestRunner.check(drone(service, heavy).getStatus() == DroneStatus.BUSY, "Heavy remains busy");

        DataStore maintenanceStore = new DataStore();
        DeliveryService maintenance = new DeliveryService(maintenanceStore, null, 1);
        long person = maintenance.registerCustomer("maintuser", "1234567890");
        long destination = maintenance.addRoute("Near", 1);
        long only = maintenance.addDrone("Only", "Heavy");
        long queued = maintenance.book(person, destination, 8, "Waiting");
        maintenance.setMaintenance(only, true);
        maintenance.dispatch();
        TestRunner.check(delivery(maintenance, queued).getStatus() == DeliveryStatus.QUEUED,
                "Maintenance drone cannot take a queued delivery");
        maintenance.setMaintenance(only, false);
        maintenance.dispatch();
        TestRunner.check(delivery(maintenance, queued).getDroneId() == only, "Maintenance can end");
    }
}
