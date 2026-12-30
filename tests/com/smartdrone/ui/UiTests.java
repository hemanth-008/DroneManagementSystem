package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.LightDrone;
import com.smartdrone.model.Parcel;
import com.smartdrone.model.Route;
import com.smartdrone.tests.TestRunner;
import com.smartdrone.service.Snapshot;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import javax.swing.JProgressBar;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public final class UiTests {
    private UiTests() { }

    public static void run() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Delivery delivery = new Delivery(1, 2, new Route(3, "Alwal", 4), new Parcel(1, "Books"));
            DeliveryTracker tracker = new DeliveryTracker();
            JProgressBar progress = find(tracker, JProgressBar.class);
            TestRunner.check(progress != null && progress.getValue() == 0, "Tracker starts empty");
            tracker.setDelivery(delivery);
            TestRunner.check(progress.getString().contains("0%"), "Queued tracker starts at zero");
            delivery.assign(new LightDrone(4, "Light 1"), 4);
            delivery.setStatus(DeliveryStatus.IN_TRANSIT);
            delivery.advanceTick();
            delivery.advanceTick();
            tracker.setDelivery(delivery);
            TestRunner.check(progress.getValue() == 50, "Tracker shows outbound progress");
            delivery.setStatus(DeliveryStatus.DELIVERED);
            tracker.setDelivery(delivery);
            TestRunner.check(progress.getValue() == 100, "Tracker shows delivered at 100 percent");
            delivery.setStatus(DeliveryStatus.CANCELLED);
            tracker.setDelivery(delivery);
            TestRunner.check(progress.getValue() == 0 && "Cancelled".equals(progress.getString()),
                    "Tracker shows cancellation");
            TestRunner.check("In transit".equals(StatusPalette.label(DeliveryStatus.IN_TRANSIT)),
                    "Status label is readable");
            TableView view = new TableView(new String[]{"ID", "Status"});
            ArrayList<Object[]> rows = new ArrayList<>();
            rows.add(new Object[]{1L, DeliveryStatus.DELIVERED});
            rows.add(new Object[]{2L, "Plain"});
            view.rows(rows);
            JTable table = find(view, JTable.class);
            Component status = table.prepareRenderer(table.getCellRenderer(0, 1), 0, 1);
            TestRunner.check(status.getForeground().equals(StatusPalette.GREEN), "Delivered table status is green");
            Component plain = table.prepareRenderer(table.getCellRenderer(1, 1), 1, 1);
            TestRunner.check(plain.getForeground().equals(table.getForeground()), "Status colors do not leak into text cells");

            delivery.resetToQueue();
            TestRunner.check(LiveMapPanel.flightFraction(delivery) == 0 && !LiveMapPanel.isReturning(delivery),
                    "Map handles an unassigned delivery");
            LightDrone drone = new LightDrone(4, "Light 1");
            delivery.assign(drone, 4);
            delivery.advanceTick();
            delivery.advanceTick();
            TestRunner.check(LiveMapPanel.flightFraction(delivery) == 0.5 && !LiveMapPanel.isReturning(delivery),
                    "Map shows outbound position");
            delivery.advanceTick();
            delivery.advanceTick();
            TestRunner.check(LiveMapPanel.flightFraction(delivery) == 1 && LiveMapPanel.isReturning(delivery),
                    "Map detects turnaround at destination");
            delivery.advanceTick();
            delivery.advanceTick();
            TestRunner.check(LiveMapPanel.flightFraction(delivery) == 0.5 && LiveMapPanel.isReturning(delivery),
                    "Map shows return position");
            drone.setStatus(DroneStatus.BUSY);
            drone.setDeliveryId(delivery.getId());
            Snapshot snapshot = new Snapshot();
            snapshot.drones.add(drone);
            snapshot.deliveries.add(delivery);
            snapshot.routes.add(new Route(3, "Alwal", 4));
            LiveMapPanel map = new LiveMapPanel();
            map.update(snapshot);
            JList<?> fleet = find(map, JList.class);
            fleet.setSelectedIndex(0);
            snapshot.drones.set(0, drone.copy());
            map.update(snapshot);
            TestRunner.check(fleet.getSelectedIndex() == 0, "Map keeps drone selection during refresh");
            snapshot.drones.clear();
            map.update(snapshot);
            TestRunner.check(fleet.isSelectionEmpty(), "Map clears selection when drone is removed");
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) { return type.cast(child); }
            if (child instanceof Container container) {
                T result = find(container, type);
                if (result != null) { return result; }
            }
        }
        return null;
    }
}
