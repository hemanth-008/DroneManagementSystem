package com.smartdrone.tests;

import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.storage.DataStore;
import com.smartdrone.storage.FileRepository;
import com.smartdrone.storage.StartupResult;
import com.smartdrone.storage.StoreLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class StorageTests {
    public static void run() throws Exception {
        Path folder = Files.createTempDirectory("smart-drone-storage-test-");
        Path file = folder.resolve("state.bin");
        try {
            FileRepository<DataStore> repository = new FileRepository<DataStore>(file);
            StoreLoader loader = new StoreLoader();
            StartupResult first = loader.open(repository);
            DeliveryService service = new DeliveryService(first.store, repository, 1);
            TestRunner.check(service.snapshot().drones.size() == 5, "Seed has five drones");
            TestRunner.check(service.snapshot().routes.size() == 5, "Seed has five routes");
            long customer = 0;
            for (com.smartdrone.model.User user : service.snapshot().users) {
                if (user.getUsername().equals("demo")) { customer = user.getId(); }
            }
            long route = service.snapshot().routes.get(0).getId();
            long delivery = service.book(customer, route, 1, "Saved parcel");
            service.dispatch();
            service.startFlight(delivery);
            service.flightTick(delivery);
            long drone = ServiceTests.delivery(service, delivery).getDroneId();
            long completed = service.book(customer, route, 1, "Completed parcel");
            service.dispatch();
            service.startFlight(completed);
            long chargingDrone = ServiceTests.delivery(service, completed).getDroneId();
            int ticks = ServiceTests.delivery(service, completed).getLegTicks() * 2;
            for (int i = 0; i < ticks; i++) { service.flightTick(completed); }
            StartupResult second = loader.open(repository);
            DeliveryService restored = new DeliveryService(second.store, repository, 1);
            TestRunner.check(ServiceTests.delivery(restored, delivery).getStatus() == DeliveryStatus.QUEUED,
                    "Unfinished delivery requeued on restart");
            TestRunner.check(ServiceTests.drone(restored, drone).getStatus() == DroneStatus.AVAILABLE
                    && ServiceTests.drone(restored, drone).getBattery() == 100,
                    "Busy drone restored at full battery");
            TestRunner.check(restored.snapshot().users.size() == 2, "Reload does not duplicate seed");
            TestRunner.check(ServiceTests.delivery(restored, completed).getStatus() == DeliveryStatus.DELIVERED
                    && ServiceTests.drone(restored, chargingDrone).getStatus() == DroneStatus.AVAILABLE
                    && ServiceTests.drone(restored, chargingDrone).getBattery() == 100,
                    "Delivered history survives charging recovery");
            Files.writeString(file, "corrupted file");
            StartupResult fresh = loader.open(repository);
            TestRunner.check(fresh.messages.size() == 2, "Corruption reported and fresh data seeded");
            int backups = 0;
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.corrupt-*")) {
                for (Path backup : files) { if (Files.isRegularFile(backup)) { backups++; } }
            }
            TestRunner.check(backups == 1, "Corrupted file backed up");
        } finally {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder)) {
                for (Path item : files) { Files.deleteIfExists(item); }
            }
            Files.deleteIfExists(folder);
        }
    }
}
