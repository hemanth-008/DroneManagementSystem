package com.smartdrone.tests;

import com.smartdrone.model.Drone;
import com.smartdrone.model.LightDrone;
import com.smartdrone.exception.DeliveryException;
import com.smartdrone.exception.DuplicateUserException;
import com.smartdrone.exception.InvalidInputException;
import com.smartdrone.exception.OutOfRangeException;
import com.smartdrone.exception.OverweightException;
import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.storage.DataStore;

public class TestRunner {
    private static int passed;
    private static int failed;

    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) {
        Drone light = new LightDrone(1, "Light 1");
        check(light.getCapacity() == 2, "Light capacity");
        check(light.outboundCost(5, 1) + light.returnCost(5) == 45, "Light flight cost");
        try {
            checkService();
        } catch (DeliveryException error) {
            check(false, "Unexpected service error: " + error.getMessage());
        }
        System.out.println("Passed: " + passed + ", failed: " + failed);
        if (failed > 0) { System.exit(1); }
    }

    private static void checkService() throws DeliveryException {
        DeliveryService service = new DeliveryService(new DataStore(), null, 6);
        long customer = service.registerCustomer("demo", "1234567890");
        try {
            service.registerCustomer("DEMO", "1234567890");
            check(false, "Duplicate username rejected");
        } catch (DuplicateUserException expected) {
            check(true, "Duplicate username rejected");
        }
        try {
            service.registerCustomer("", "1234567890");
            check(false, "Blank username rejected");
        } catch (InvalidInputException expected) {
            check(true, "Blank username rejected");
        }
        service.addDrone("Light", "Light");
        service.addDrone("Medium", "Medium");
        service.addDrone("Heavy", "Heavy");
        long route = service.addRoute("Test", 5);
        long far = service.addRoute("Far", 6);
        try {
            service.book(customer, route, 11, "Parcel");
            check(false, "Overweight rejected");
        } catch (OverweightException expected) {
            check(true, "Overweight rejected");
        }
        try {
            service.book(customer, far, 10, "Parcel");
            check(false, "Out of range rejected");
        } catch (OutOfRangeException expected) {
            check(true, "Out of range rejected");
        }
        long first = service.book(customer, route, 1, "Small");
        long second = service.book(customer, route, 4, "Medium");
        long third = service.book(customer, route, 8, "Heavy");
        long fourth = service.book(customer, route, 8, "Waiting");
        service.dispatch();
        for (Delivery delivery : service.snapshot().deliveries) {
            if (delivery.getId() == first) { check(delivery.getStatus() == DeliveryStatus.ASSIGNED, "Light assigned"); }
            if (delivery.getId() == second) { check(delivery.getStatus() == DeliveryStatus.ASSIGNED, "Medium assigned"); }
            if (delivery.getId() == third) { check(delivery.getStatus() == DeliveryStatus.ASSIGNED, "Heavy assigned"); }
            if (delivery.getId() == fourth) { check(delivery.getStatus() == DeliveryStatus.QUEUED, "Second heavy queued"); }
        }
    }
}
