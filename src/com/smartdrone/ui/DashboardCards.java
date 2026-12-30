package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

class DashboardCards extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JLabel available;
    private final JLabel active;
    private final JLabel queued;
    private final JLabel delivered;

    DashboardCards() {
        super(new GridLayout(1, 4, 10, 0));
        available = addCard("Available drones", new Color(222, 242, 230), new Color(28, 105, 68));
        active = addCard("Active deliveries", new Color(222, 235, 250), new Color(34, 83, 145));
        queued = addCard("Queued deliveries", new Color(255, 239, 208), new Color(137, 83, 17));
        delivered = addCard("Delivered parcels", new Color(235, 227, 250), new Color(95, 59, 147));
    }

    private JLabel addCard(String title, Color background, Color foreground) {
        JPanel card = new JPanel(new BorderLayout(0, 3));
        card.setBackground(background);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(foreground, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel caption = new JLabel(title);
        caption.setForeground(foreground);
        JLabel value = new JLabel("0");
        value.setForeground(foreground);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
        card.add(caption, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        add(card);
        return value;
    }

    void update(Snapshot snapshot) {
        int availableCount = 0;
        int activeCount = 0;
        int queuedCount = 0;
        int deliveredCount = 0;
        for (Drone drone : snapshot.drones) {
            if (drone.getStatus() == DroneStatus.AVAILABLE) { availableCount++; }
        }
        for (Delivery delivery : snapshot.deliveries) {
            DeliveryStatus status = delivery.getStatus();
            if (status == DeliveryStatus.ASSIGNED || status == DeliveryStatus.IN_TRANSIT) { activeCount++; }
            if (status == DeliveryStatus.QUEUED) { queuedCount++; }
            if (status == DeliveryStatus.DELIVERED) { deliveredCount++; }
        }
        available.setText(String.valueOf(availableCount));
        active.setText(String.valueOf(activeCount));
        queued.setText(String.valueOf(queuedCount));
        delivered.setText(String.valueOf(deliveredCount));
    }
}
