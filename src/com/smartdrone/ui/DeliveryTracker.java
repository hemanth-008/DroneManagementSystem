package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

class DeliveryTracker extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] STAGES = {"Queued", "Assigned", "In transit", "Delivered"};
    private final JLabel heading = new JLabel("Select a delivery to view its progress");
    private final JLabel[] stages = new JLabel[STAGES.length];
    private final JProgressBar progress = new JProgressBar(0, 100);

    DeliveryTracker() {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        add(heading, BorderLayout.NORTH);
        JPanel steps = new JPanel(new GridLayout(1, STAGES.length, 6, 0));
        for (int i = 0; i < STAGES.length; i++) {
            stages[i] = new JLabel((i + 1) + "  " + STAGES[i], SwingConstants.CENTER);
            stages[i].setOpaque(true);
            steps.add(stages[i]);
        }
        add(steps, BorderLayout.CENTER);
        progress.setStringPainted(true);
        add(progress, BorderLayout.SOUTH);
        setDelivery(null);
    }

    void setDelivery(Delivery delivery) {
        int current = -1;
        int percent = 0;
        if (delivery != null) {
            DeliveryStatus status = delivery.getStatus();
            heading.setText("Delivery #" + delivery.getId() + "  |  " + delivery.getDestination()
                    + "  |  " + StatusPalette.label(status));
            switch (status) {
                case QUEUED -> current = 0;
                case ASSIGNED -> current = 1;
                case IN_TRANSIT -> current = 2;
                case DELIVERED -> current = 3;
                case CANCELLED -> current = -1;
            }
            if (status == DeliveryStatus.DELIVERED) { percent = 100; }
            else if (status == DeliveryStatus.IN_TRANSIT && delivery.getLegTicks() > 0) {
                percent = Math.min(100, Math.max(0, delivery.getElapsedTicks() * 100 / delivery.getLegTicks()));
            }
        } else {
            heading.setText("Select a delivery to view its progress");
        }
        for (int i = 0; i < stages.length; i++) {
            Color color = i < current ? StatusPalette.GREEN : i == current
                    ? i == 0 ? StatusPalette.AMBER : i == 3 ? StatusPalette.GREEN : StatusPalette.BLUE
                    : StatusPalette.MUTED;
            Color background = i <= current && current >= 0
                    ? new Color((color.getRed() + 3 * 255) / 4, (color.getGreen() + 3 * 255) / 4,
                            (color.getBlue() + 3 * 255) / 4)
                    : StatusPalette.NEUTRAL_BACKGROUND;
            stages[i].setForeground(color);
            stages[i].setBackground(background);
            stages[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(3, 0, 0, 0, color),
                    BorderFactory.createEmptyBorder(5, 2, 5, 2)));
        }
        progress.setValue(percent);
        progress.setString(delivery == null ? "No delivery selected"
                : delivery.getStatus() == DeliveryStatus.CANCELLED ? "Cancelled"
                : "Delivery progress  " + percent + "%");
    }
}
