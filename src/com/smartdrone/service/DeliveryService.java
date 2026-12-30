package com.smartdrone.service;

import com.smartdrone.exception.DeliveryException;
import com.smartdrone.exception.DuplicateUserException;
import com.smartdrone.exception.InvalidInputException;
import com.smartdrone.exception.InvalidOperationException;
import com.smartdrone.exception.OutOfRangeException;
import com.smartdrone.exception.OverweightException;
import com.smartdrone.model.Customer;
import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.HeavyDrone;
import com.smartdrone.model.LightDrone;
import com.smartdrone.model.MediumDrone;
import com.smartdrone.model.Parcel;
import com.smartdrone.model.Route;
import com.smartdrone.model.User;
import com.smartdrone.storage.DataStore;
import com.smartdrone.storage.Repository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Locale;

public class DeliveryService {
    private final DataStore store;
    private final Repository<DataStore> repository;
    private final int ticksPerKm;
    private DataChangeListener listener;

    public DeliveryService(DataStore store, Repository<DataStore> repository, int ticksPerKm) {
        this.store = store;
        this.repository = repository;
        this.ticksPerKm = Math.max(1, ticksPerKm);
    }

    public void setListener(DataChangeListener listener) {
        synchronized (store) { this.listener = listener; }
    }

    private void changed(boolean wakeDispatcher) {
        if (repository != null) {
            try {
                repository.save(store);
            } catch (IOException error) {
                if (listener != null) { listener.saveFailed("Could not save data: " + error.getMessage()); }
            }
        }
        if (listener != null) { listener.dataChanged(); }
        if (wakeDispatcher) { store.notifyAll(); }
    }

    public Snapshot snapshot() {
        synchronized (store) {
            Snapshot result = new Snapshot();
            result.dispatchPaused = store.isDispatchPaused();
            ArrayList<Long> ids = new ArrayList<Long>(store.users().keySet());
            Collections.sort(ids);
            for (Long id : ids) { result.users.add(store.users().get(id).copy()); }
            ids = new ArrayList<Long>(store.drones().keySet());
            Collections.sort(ids);
            for (Long id : ids) { result.drones.add(store.drones().get(id).copy()); }
            ids = new ArrayList<Long>(store.routes().keySet());
            Collections.sort(ids);
            for (Long id : ids) { result.routes.add(store.routes().get(id).copy()); }
            ids = new ArrayList<Long>(store.deliveries().keySet());
            Collections.sort(ids);
            for (Long id : ids) { result.deliveries.add(store.deliveries().get(id).copy()); }
            return result;
        }
    }

    private String validName(String value, String label) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        return value.trim();
    }

    private double positive(double value, String label) throws InvalidInputException {
        if (!Double.isFinite(value) || value <= 0) {
            throw new InvalidInputException(label + " must be a number above zero.");
        }
        return value;
    }

    public long registerCustomer(String username, String phone) throws DeliveryException {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new InvalidInputException("Username must have 3 to 20 letters, digits or underscores.");
        }
        if (phone == null || !phone.matches("[0-9]{10}")) {
            throw new InvalidInputException("Phone must have 10 digits.");
        }
        synchronized (store) {
            for (User user : store.users().values()) {
                if (user.getUsername().toLowerCase(Locale.ROOT).equals(username.toLowerCase(Locale.ROOT))) {
                    throw new DuplicateUserException("That username already exists.");
                }
            }
            long id = store.nextId();
            store.users().put(id, new Customer(id, username, phone));
            changed(false);
            return id;
        }
    }

    public long addDrone(String name, String type) throws DeliveryException {
        name = validName(name, "Drone name");
        if (!"Light".equals(type) && !"Medium".equals(type) && !"Heavy".equals(type)) {
            throw new InvalidInputException("Choose a drone type.");
        }
        synchronized (store) {
            for (Drone drone : store.drones().values()) {
                if (drone.getName().equalsIgnoreCase(name)) {
                    throw new InvalidInputException("That drone name already exists.");
                }
            }
            long id = store.nextId();
            Drone drone;
            if ("Light".equals(type)) { drone = new LightDrone(id, name); }
            else if ("Medium".equals(type)) { drone = new MediumDrone(id, name); }
            else if ("Heavy".equals(type)) { drone = new HeavyDrone(id, name); }
            else { throw new InvalidInputException("Choose a drone type."); }
            store.drones().put(id, drone);
            changed(true);
            return id;
        }
    }

    private Drone findDrone(long id) throws InvalidOperationException {
        Drone drone = store.drones().get(id);
        if (drone == null) { throw new InvalidOperationException("Drone not found."); }
        return drone;
    }

    public void renameDrone(long id, String name) throws DeliveryException {
        name = validName(name, "Drone name");
        synchronized (store) {
            Drone drone = findDrone(id);
            for (Drone other : store.drones().values()) {
                if (other.getId() != id && other.getName().equalsIgnoreCase(name)) {
                    throw new InvalidInputException("That drone name already exists.");
                }
            }
            drone.setName(name);
            changed(false);
        }
    }

    public void setMaintenance(long id, boolean maintenance) throws DeliveryException {
        synchronized (store) {
            Drone drone = findDrone(id);
            if (drone.getStatus() == DroneStatus.BUSY || drone.getStatus() == DroneStatus.CHARGING) {
                throw new InvalidOperationException("A busy or charging drone cannot change maintenance status.");
            }
            drone.setStatus(maintenance ? DroneStatus.MAINTENANCE : DroneStatus.AVAILABLE);
            changed(!maintenance);
        }
    }

    public void deleteDrone(long id) throws DeliveryException {
        synchronized (store) {
            Drone drone = findDrone(id);
            if (drone.getStatus() == DroneStatus.BUSY || drone.getStatus() == DroneStatus.CHARGING) {
                throw new InvalidOperationException("A busy or charging drone cannot be deleted.");
            }
            store.drones().remove(id);
            changed(true);
        }
    }

    public long addRoute(String destination, double distance) throws DeliveryException {
        destination = validName(destination, "Destination");
        positive(distance, "Distance");
        synchronized (store) {
            long id = store.nextId();
            store.routes().put(id, new Route(id, destination, distance));
            changed(false);
            return id;
        }
    }

    public void editRoute(long id, String destination, double distance) throws DeliveryException {
        destination = validName(destination, "Destination");
        positive(distance, "Distance");
        synchronized (store) {
            Route route = store.routes().get(id);
            if (route == null) { throw new InvalidOperationException("Route not found."); }
            route.setDestination(destination);
            route.setDistance(distance);
            changed(false);
        }
    }

    private void checkActive(long id, boolean customer) throws InvalidOperationException {
        for (Delivery delivery : store.deliveries().values()) {
            boolean matches = customer ? delivery.getCustomerId() == id : delivery.getRouteId() == id;
            if (matches && delivery.isActive()) {
                throw new InvalidOperationException("This record has active deliveries.");
            }
        }
    }

    public void deleteRoute(long id) throws DeliveryException {
        synchronized (store) {
            if (!store.routes().containsKey(id)) { throw new InvalidOperationException("Route not found."); }
            checkActive(id, false);
            store.routes().remove(id);
            changed(false);
        }
    }

    public void deleteCustomer(long id) throws DeliveryException {
        synchronized (store) {
            if (!(store.users().get(id) instanceof Customer)) {
                throw new InvalidOperationException("Customer not found.");
            }
            checkActive(id, true);
            store.users().remove(id);
            changed(false);
        }
    }

    public long book(long customerId, long routeId, double weight, String description) throws DeliveryException {
        positive(weight, "Weight");
        description = validName(description, "Description");
        synchronized (store) {
            if (!(store.users().get(customerId) instanceof Customer)) {
                throw new InvalidOperationException("Customer not found.");
            }
            Route route = store.routes().get(routeId);
            if (route == null) { throw new InvalidOperationException("Route not found."); }
            boolean canLift = false;
            boolean canReach = false;
            for (Drone drone : store.drones().values()) {
                if (drone.getStatus() != DroneStatus.MAINTENANCE && weight <= drone.getCapacity()) {
                    canLift = true;
                    if (required(drone, route.getDistance(), weight) <= 100) { canReach = true; }
                }
            }
            if (!canLift) { throw new OverweightException("No drone outside maintenance can lift this parcel."); }
            if (!canReach) { throw new OutOfRangeException("No suitable drone can reach this route on a full battery."); }
            long id = store.nextId();
            Delivery delivery = new Delivery(id, customerId, route, new Parcel(weight, description));
            store.deliveries().put(id, delivery);
            store.queue().add(id);
            changed(true);
            return id;
        }
    }

    private double required(Drone drone, double distance, double weight) {
        return drone.outboundCost(distance, weight) + drone.returnCost(distance) + 20;
    }

    private boolean eligible(Drone drone, Delivery delivery) {
        return drone.getStatus() == DroneStatus.AVAILABLE
                && drone.getCapacity() >= delivery.getParcel().getWeight()
                && drone.getBattery() >= required(drone, delivery.getDistance(), delivery.getParcel().getWeight());
    }

    private void assign(Drone drone, Delivery delivery) {
        int ticks = Math.max(1, (int) Math.ceil(delivery.getDistance() * ticksPerKm));
        delivery.assign(drone, ticks);
        drone.setStatus(DroneStatus.BUSY);
        drone.setDeliveryId(delivery.getId());
    }

    public void dispatch() {
        synchronized (store) {
            if (store.isDispatchPaused()) { return; }
            boolean changedState = false;
            Iterator<Long> iterator = store.queue().iterator();
            while (iterator.hasNext()) {
                Delivery delivery = store.deliveries().get(iterator.next());
                if (delivery == null || delivery.getStatus() != DeliveryStatus.QUEUED) {
                    iterator.remove();
                    changedState = true;
                    continue;
                }
                Drone best = null;
                for (Drone drone : store.drones().values()) {
                    if (eligible(drone, delivery) && (best == null
                            || drone.getCapacity() < best.getCapacity()
                            || (drone.getCapacity() == best.getCapacity() && drone.getBattery() > best.getBattery())
                            || (drone.getCapacity() == best.getCapacity() && drone.getBattery() == best.getBattery()
                                && drone.getId() < best.getId()))) {
                        best = drone;
                    }
                }
                if (best != null) {
                    assign(best, delivery);
                    iterator.remove();
                    changedState = true;
                }
            }
            if (changedState) { changed(false); }
        }
    }

    public void setDispatchPaused(boolean paused) {
        synchronized (store) {
            store.setDispatchPaused(paused);
            changed(true);
        }
    }

    private Delivery findDelivery(long id) throws InvalidOperationException {
        Delivery delivery = store.deliveries().get(id);
        if (delivery == null) { throw new InvalidOperationException("Delivery not found."); }
        return delivery;
    }

    public void cancel(long customerId, long deliveryId) throws DeliveryException {
        synchronized (store) {
            Delivery delivery = findDelivery(deliveryId);
            if (delivery.getCustomerId() != customerId || delivery.getStatus() != DeliveryStatus.QUEUED) {
                throw new InvalidOperationException("Only your queued deliveries can be cancelled.");
            }
            delivery.setStatus(DeliveryStatus.CANCELLED);
            store.queue().remove(deliveryId);
            changed(true);
        }
    }

    public void manualAssign(long deliveryId, long droneId) throws DeliveryException {
        synchronized (store) {
            Delivery delivery = findDelivery(deliveryId);
            Drone drone = findDrone(droneId);
            if (delivery.getStatus() != DeliveryStatus.QUEUED || !eligible(drone, delivery)) {
                throw new InvalidOperationException("Choose a queued delivery and an eligible available drone.");
            }
            assign(drone, delivery);
            store.queue().remove(deliveryId);
            changed(true);
        }
    }

    public ArrayList<Long> assignedIds() {
        synchronized (store) {
            ArrayList<Long> ids = new ArrayList<Long>();
            for (Delivery delivery : store.deliveries().values()) {
                if (delivery.getStatus() == DeliveryStatus.ASSIGNED) { ids.add(delivery.getId()); }
            }
            return ids;
        }
    }

    public long droneForDelivery(long id) {
        synchronized (store) {
            Delivery delivery = store.deliveries().get(id);
            return delivery == null ? 0 : delivery.getDroneId();
        }
    }

    public boolean startFlight(long id) {
        synchronized (store) {
            Delivery delivery = store.deliveries().get(id);
            if (delivery == null || delivery.getStatus() != DeliveryStatus.ASSIGNED) { return false; }
            delivery.setStatus(DeliveryStatus.IN_TRANSIT);
            changed(false);
            return true;
        }
    }

    public boolean flightTick(long id) {
        synchronized (store) {
            Delivery delivery = store.deliveries().get(id);
            if (delivery == null) { return false; }
            Drone drone = store.drones().get(delivery.getDroneId());
            if (drone == null || drone.getStatus() != DroneStatus.BUSY
                    || drone.getDeliveryId() != id) { return false; }
            delivery.advanceTick();
            int tick = delivery.getElapsedTicks();
            int leg = delivery.getLegTicks();
            if (tick <= leg) {
                drone.setBattery(delivery.getStartingBattery() - delivery.getOutboundCost() * tick / leg);
                if (tick == leg) { delivery.setStatus(DeliveryStatus.DELIVERED); }
            } else {
                drone.setBattery(delivery.getStartingBattery() - delivery.getOutboundCost()
                        - delivery.getReturnCost() * (tick - leg) / leg);
            }
            if (tick >= 2 * leg) {
                drone.setStatus(DroneStatus.CHARGING);
                drone.setDeliveryId(0);
                changed(false);
                return false;
            }
            changed(false);
            return true;
        }
    }

    public boolean chargeTick(long droneId, double amount) {
        synchronized (store) {
            Drone drone = store.drones().get(droneId);
            if (drone == null || drone.getStatus() != DroneStatus.CHARGING) { return false; }
            drone.setBattery(drone.getBattery() + amount);
            if (drone.getBattery() >= 100) {
                drone.setStatus(DroneStatus.AVAILABLE);
                changed(true);
                return false;
            }
            changed(false);
            return true;
        }
    }
}
