package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.LightDrone;
import com.smartdrone.model.Parcel;
import com.smartdrone.model.Route;
import com.smartdrone.tests.TestRunner;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import javax.swing.JProgressBar;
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
