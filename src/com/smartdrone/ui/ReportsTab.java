package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

class ReportsTab extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JLabel summary = new JLabel();
    private final TableView statuses = new TableView(new String[]{"Status", "Count"});
    private final TableView drones = new TableView(new String[]{"ID", "Drone", "Assigned", "Delivered"});

    ReportsTab() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(summary, BorderLayout.NORTH);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, statuses, drones);
        split.setResizeWeight(0.35);
        add(split, BorderLayout.CENTER);
    }

    void refresh(Snapshot snapshot) {
        HashMap<DeliveryStatus, Integer> counts = new HashMap<DeliveryStatus, Integer>();
        HashMap<Long, Integer> assigned = new HashMap<Long, Integer>();
        HashMap<Long, Integer> delivered = new HashMap<Long, Integer>();
        HashMap<Long, String> names = new HashMap<Long, String>();
        for (DeliveryStatus status : DeliveryStatus.values()) { counts.put(status, 0); }
        for (Drone drone : snapshot.drones) { names.put(drone.getId(), drone.getName()); }
        double weight = 0;
        for (Delivery delivery : snapshot.deliveries) {
            DeliveryStatus status = delivery.getStatus();
            counts.put(status, counts.get(status) + 1);
            long id = delivery.getDroneId();
            if (id != 0) {
                if (!names.containsKey(id)) { names.put(id, "Deleted #" + id); }
                assigned.put(id, assigned.getOrDefault(id, 0) + 1);
                if (status == DeliveryStatus.DELIVERED) {
                    delivered.put(id, delivered.getOrDefault(id, 0) + 1);
                }
            }
            if (status == DeliveryStatus.DELIVERED) { weight += delivery.getParcel().getWeight(); }
        }
        ArrayList<Object[]> statusRows = new ArrayList<Object[]>();
        for (DeliveryStatus status : DeliveryStatus.values()) {
            statusRows.add(new Object[]{status, counts.get(status)});
        }
        statuses.rows(statusRows);
        ArrayList<Long> ids = new ArrayList<Long>(names.keySet());
        Collections.sort(ids);
        ArrayList<Object[]> droneRows = new ArrayList<Object[]>();
        int busiestCount = 0;
        String busiest = "None";
        for (Long id : ids) {
            int completed = delivered.getOrDefault(id, 0);
            droneRows.add(new Object[]{id, names.get(id), assigned.getOrDefault(id, 0), completed});
            if (completed > busiestCount) {
                busiestCount = completed;
                busiest = names.get(id);
            }
        }
        drones.rows(droneRows);
        summary.setText(String.format(Locale.ROOT, "Delivered weight: %.2f kg     Busiest drone: %s (%d delivered)",
                weight, busiest, busiestCount));
    }
}
