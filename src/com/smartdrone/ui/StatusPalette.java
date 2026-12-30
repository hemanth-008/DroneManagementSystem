package com.smartdrone.ui;

import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.DroneStatus;
import java.awt.Color;

final class StatusPalette {
    static final Color MUTED = new Color(91, 103, 115);
    static final Color NEUTRAL_BACKGROUND = new Color(235, 239, 243);
    static final Color BLUE = new Color(35, 91, 155);
    static final Color GREEN = new Color(30, 113, 73);
    static final Color AMBER = new Color(139, 83, 17);
    static final Color RED = new Color(156, 53, 53);

    private StatusPalette() { }

    static Color foreground(Object status) {
        if (status == DeliveryStatus.DELIVERED || status == DroneStatus.AVAILABLE) { return GREEN; }
        if (status == DeliveryStatus.ASSIGNED || status == DeliveryStatus.IN_TRANSIT
                || status == DroneStatus.BUSY) { return BLUE; }
        if (status == DeliveryStatus.QUEUED || status == DroneStatus.CHARGING) { return AMBER; }
        if (status == DeliveryStatus.CANCELLED) { return RED; }
        return MUTED;
    }

    static Color background(Object status) {
        Color color = foreground(status);
        return new Color((color.getRed() + 3 * 255) / 4,
                (color.getGreen() + 3 * 255) / 4, (color.getBlue() + 3 * 255) / 4);
    }

    static String label(Object status) {
        if (status == DeliveryStatus.IN_TRANSIT) { return "In transit"; }
        String text = status.toString().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
