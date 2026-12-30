package com.smartdrone.storage;

import com.smartdrone.model.Admin;
import com.smartdrone.model.Customer;
import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.HeavyDrone;
import com.smartdrone.model.LightDrone;
import com.smartdrone.model.MediumDrone;
import com.smartdrone.model.Route;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;

public class StoreLoader {
    public StartupResult open(FileRepository<DataStore> repository) throws IOException {
        DataStore store;
        String message = null;
        try {
            store = repository.load();
        } catch (IOException | ClassCastException error) {
            Path backup = repository.backupCorrupt();
            message = "The saved data could not be read. A backup was saved at " + backup + ".";
            store = null;
        }
        if (store == null) { store = new DataStore(); }
        StartupResult result = new StartupResult(store);
        if (message != null) { result.messages.add(message); }
        synchronized (store) {
            boolean empty = store.users().isEmpty() && store.drones().isEmpty()
                    && store.routes().isEmpty() && store.deliveries().isEmpty();
            if (empty) {
                seed(store);
                result.messages.add("Demo data was created.");
            } else {
                recover(store);
            }
            repository.save(store);
        }
        return result;
    }

    private void recover(DataStore store) {
        store.queue().clear();
        ArrayList<Long> ids = new ArrayList<Long>(store.deliveries().keySet());
        Collections.sort(ids);
        for (Long id : ids) {
            Delivery delivery = store.deliveries().get(id);
            if (delivery.isActive()) {
                delivery.resetToQueue();
                store.queue().add(id);
            }
        }
        for (Drone drone : store.drones().values()) {
            if (drone.getStatus() == DroneStatus.BUSY || drone.getStatus() == DroneStatus.CHARGING) {
                drone.setStatus(DroneStatus.AVAILABLE);
                drone.setBattery(100);
                drone.setDeliveryId(0);
            }
        }
    }

    private void seed(DataStore store) {
        long admin = store.nextId();
        store.users().put(admin, new Admin(admin, "admin", "0000000000"));
        long customer = store.nextId();
        store.users().put(customer, new Customer(customer, "demo", "1111111111"));
        for (int i = 1; i <= 2; i++) {
            long id = store.nextId();
            store.drones().put(id, new LightDrone(id, "Light " + i));
        }
        for (int i = 1; i <= 2; i++) {
            long id = store.nextId();
            store.drones().put(id, new MediumDrone(id, "Medium " + i));
        }
        long heavy = store.nextId();
        store.drones().put(heavy, new HeavyDrone(heavy, "Heavy 1"));
        String[] names = {"Kompally", "Suchitra", "Alwal", "Bowenpally", "Medchal"};
        for (int i = 0; i < names.length; i++) {
            long id = store.nextId();
            store.routes().put(id, new Route(id, names[i], i + 2));
        }
    }
}
