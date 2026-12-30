package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.Route;
import com.smartdrone.service.Snapshot;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.JPanel;

class LiveMapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private transient Snapshot snapshot = new Snapshot();
    private static final Color BACKGROUND = new Color(239, 246, 244);
    private static final Color ROUTE_COLOR = new Color(112, 145, 139);
    private static final Color HUB_COLOR = new Color(30, 72, 108);

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, getWidth(), getHeight());
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            int radius = Math.max(20, Math.min(getWidth() / 2 - 90, getHeight() / 2 - 55));
            double maxDistance = 1;
            for (Route route : snapshot.routes) { maxDistance = Math.max(maxDistance, route.getDistance()); }
            for (Delivery delivery : snapshot.deliveries) {
                maxDistance = Math.max(maxDistance, delivery.getDistance());
            }
            int count = snapshot.routes.size();
            for (int i = 0; i < count; i++) {
                Route route = snapshot.routes.get(i);
                Point point = destination(i, count, route.getDistance(), maxDistance, cx, cy, radius);
                g.setColor(ROUTE_COLOR);
                g.setStroke(new BasicStroke(1.5f));
                g.drawLine(cx, cy, point.x, point.y);
                g.fillOval(point.x - 5, point.y - 5, 10, 10);
                g.setColor(HUB_COLOR);
                String label = route.getDestination() + " (" + route.getDistance() + " km)";
                FontMetrics metrics = g.getFontMetrics();
                int x = Math.max(4, Math.min(getWidth() - metrics.stringWidth(label) - 4, point.x + 8));
                int y = Math.max(34, Math.min(getHeight() - 8, point.y - 8));
                g.drawString(label, x, y);
            }
            g.setColor(HUB_COLOR);
            g.fillOval(cx - 9, cy - 9, 18, 18);
            g.drawString("Hub", cx - 14, cy + 52);
            int hubIndex = 0;
            for (Drone drone : snapshot.drones) {
                Point position = null;
                if (drone.getStatus() == DroneStatus.BUSY) {
                    Delivery delivery = findDelivery(drone.getDeliveryId());
                    if (delivery != null && delivery.getLegTicks() > 0) {
                        int routeIndex = routeIndex(delivery.getRouteId());
                        int routeCount = Math.max(1, count);
                        Point end = destination(routeIndex < 0 ? 0 : routeIndex, routeCount,
                                delivery.getDistance(), maxDistance, cx, cy, radius);
                        double fraction = (double) delivery.getElapsedTicks() / delivery.getLegTicks();
                        if (fraction > 1) { fraction = 2 - fraction; }
                        fraction = Math.max(0, Math.min(1, fraction));
                        int x = (int) (cx + (end.x - cx) * fraction);
                        int y = (int) (cy + (end.y - cy) * fraction);
                        position = new Point(x, y);
                    }
                }
                if (position == null) {
                    double angle = hubIndex * 2 * Math.PI / Math.max(6, snapshot.drones.size());
                    position = new Point(cx + (int) (28 * Math.cos(angle)),
                            cy + (int) (28 * Math.sin(angle)));
                    hubIndex++;
                }
                if (drone.getStatus() == DroneStatus.BUSY) { g.setColor(new Color(220, 99, 40)); }
                else if (drone.getStatus() == DroneStatus.CHARGING) { g.setColor(new Color(190, 144, 23)); }
                else if (drone.getStatus() == DroneStatus.MAINTENANCE) { g.setColor(Color.GRAY); }
                else { g.setColor(new Color(40, 132, 82)); }
                g.fillOval(position.x - 6, position.y - 6, 12, 12);
            }
            g.setColor(HUB_COLOR);
            g.drawString("Drone colors  •  green available  •  orange busy  •  gold charging  •  gray maintenance",
                    12, 20);
        } finally {
            g.dispose();
        }
    }

    private Point destination(int index, int count, double distance, double maximum,
            int cx, int cy, int radius) {
        double angle = -Math.PI / 2 + index * 2 * Math.PI / Math.max(1, count);
        double length = radius * distance / maximum;
        return new Point(cx + (int) (length * Math.cos(angle)), cy + (int) (length * Math.sin(angle)));
    }

    private Delivery findDelivery(long id) {
        for (Delivery delivery : snapshot.deliveries) {
            if (delivery.getId() == id) { return delivery; }
        }
        return null;
    }

    private int routeIndex(long id) {
        for (int i = 0; i < snapshot.routes.size(); i++) {
            if (snapshot.routes.get(i).getId() == id) { return i; }
        }
        return -1;
    }
}
