package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.Route;
import com.smartdrone.service.Snapshot;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

class LiveMapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private transient Snapshot snapshot = new Snapshot();
    private final DefaultListModel<String> fleet = new DefaultListModel<String>();
    private final MapCanvas canvas = new MapCanvas();
    private static final Color BACKGROUND = new Color(239, 246, 244);
    private static final Color ROUTE_COLOR = new Color(112, 145, 139);
    private static final Color HUB_COLOR = new Color(30, 72, 108);

    LiveMapPanel() {
        super(new BorderLayout(8, 0));
        add(canvas, BorderLayout.CENTER);
        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
        sidebar.setPreferredSize(new Dimension(220, 0));
        JLabel heading = new JLabel("Fleet battery");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 17f));
        sidebar.add(heading, BorderLayout.NORTH);
        JList<String> list = new JList<String>(fleet);
        list.setFixedCellHeight(28);
        sidebar.add(new JScrollPane(list), BorderLayout.CENTER);
        add(sidebar, BorderLayout.EAST);
    }

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        if (fleet.size() != snapshot.drones.size()) {
            fleet.clear();
            for (Drone drone : snapshot.drones) { fleet.addElement(batteryLabel(drone)); }
        } else {
            for (int i = 0; i < snapshot.drones.size(); i++) {
                String label = batteryLabel(snapshot.drones.get(i));
                if (!label.equals(fleet.getElementAt(i))) { fleet.setElementAt(label, i); }
            }
        }
        canvas.repaint();
    }

    private String batteryLabel(Drone drone) {
        return drone.getName() + "  |  " + Math.round(drone.getBattery()) + "%";
    }

    private class MapCanvas extends JPanel {
        private static final long serialVersionUID = 1L;

        MapCanvas() {
            setFont(new JLabel().getFont());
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
                int radius = Math.max(20, Math.min(getWidth() / 2 - 70, getHeight() / 2 - 75));
                double maxDistance = 1;
                for (Route route : snapshot.routes) {
                    maxDistance = Math.max(maxDistance, route.getDistance());
                }
                for (Delivery delivery : snapshot.deliveries) {
                    maxDistance = Math.max(maxDistance, delivery.getDistance());
                }
                int count = snapshot.routes.size();
                ArrayList<Rectangle> occupied = new ArrayList<Rectangle>();
                FontMetrics metrics = g.getFontMetrics();
                for (int i = 0; i < count; i++) {
                    Route route = snapshot.routes.get(i);
                    Point point = destination(i, count, route.getDistance(), maxDistance, cx, cy, radius);
                    g.setColor(ROUTE_COLOR);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawLine(cx, cy, point.x, point.y);
                    g.fillOval(point.x - 5, point.y - 5, 10, 10);
                    g.setColor(HUB_COLOR);
                    String label = route.getDestination() + " (" + route.getDistance() + " km)";
                    int x = Math.max(4, Math.min(getWidth() - metrics.stringWidth(label) - 4, point.x + 8));
                    int y = Math.max(55, Math.min(getHeight() - 8, point.y - 8));
                    g.drawString(label, x, y);
                    occupied.add(new Rectangle(x, y - metrics.getAscent(),
                            metrics.stringWidth(label), metrics.getHeight()));
                    occupied.add(new Rectangle(point.x - 6, point.y - 6, 12, 12));
                }
                g.setColor(HUB_COLOR);
                g.fillOval(cx - 9, cy - 9, 18, 18);
                g.drawString("Hub", cx - 14, cy + 52);
                occupied.add(new Rectangle(cx - 16, cy + 38, 38, 18));
                occupied.add(new Rectangle(cx - 10, cy - 10, 20, 20));
                int hubIndex = 0;
                ArrayList<Point> positions = new ArrayList<Point>();
                for (Drone drone : snapshot.drones) {
                    Point position = flightPosition(drone, count, maxDistance, cx, cy, radius);
                    if (position == null) {
                        double angle = hubIndex * 2 * Math.PI / Math.max(6, snapshot.drones.size());
                        position = new Point(cx + (int) (28 * Math.cos(angle)),
                                cy + (int) (28 * Math.sin(angle)));
                        hubIndex++;
                    }
                    positions.add(position);
                    occupied.add(new Rectangle(position.x - 7, position.y - 7, 14, 14));
                }
                for (int i = 0; i < snapshot.drones.size(); i++) {
                    Drone drone = snapshot.drones.get(i);
                    Point position = positions.get(i);
                    if (drone.getStatus() == DroneStatus.BUSY) { g.setColor(new Color(220, 99, 40)); }
                    else if (drone.getStatus() == DroneStatus.CHARGING) { g.setColor(new Color(190, 144, 23)); }
                    else if (drone.getStatus() == DroneStatus.MAINTENANCE) { g.setColor(Color.GRAY); }
                    else { g.setColor(new Color(40, 132, 82)); }
                    g.fillOval(position.x - 6, position.y - 6, 12, 12);
                    if (drone.getStatus() == DroneStatus.BUSY) {
                        drawFlightLabel(g, drone, position, occupied);
                    }
                }
                g.setColor(HUB_COLOR);
                g.drawString("Green: available  |  Orange: busy", 12, 20);
                g.drawString("Gold: charging  |  Gray: maintenance", 12, 40);
            } finally {
                g.dispose();
            }
        }

        private Point flightPosition(Drone drone, int count, double maximum,
                int cx, int cy, int radius) {
            if (drone.getStatus() != DroneStatus.BUSY) { return null; }
            Delivery delivery = findDelivery(drone.getDeliveryId());
            if (delivery == null || delivery.getLegTicks() <= 0) { return null; }
            int index = routeIndex(delivery.getRouteId());
            Point end = destination(index < 0 ? 0 : index, Math.max(1, count),
                    delivery.getDistance(), maximum, cx, cy, radius);
            double fraction = (double) delivery.getElapsedTicks() / delivery.getLegTicks();
            if (fraction > 1) { fraction = 2 - fraction; }
            fraction = Math.max(0, Math.min(1, fraction));
            return new Point((int) (cx + (end.x - cx) * fraction),
                    (int) (cy + (end.y - cy) * fraction));
        }

        private void drawFlightLabel(Graphics2D g, Drone drone, Point point, ArrayList<Rectangle> occupied) {
            String label = batteryLabel(drone);
            FontMetrics metrics = g.getFontMetrics();
            int width = metrics.stringWidth(label) + 10;
            int height = metrics.getHeight() + 4;
            int[] xs = {point.x + 9, point.x - width - 9, point.x + 9, point.x - width - 9};
            int[] ys = {point.y - height - 4, point.y - height - 4, point.y + 5, point.y + 5};
            Rectangle chosen = null;
            for (int i = 0; i < xs.length; i++) {
                Rectangle candidate = new Rectangle(xs[i], ys[i], width, height);
                if (candidate.x < 2 || candidate.y < 44 || candidate.getMaxX() > getWidth() - 2
                        || candidate.getMaxY() > getHeight() - 2) { continue; }
                boolean overlaps = false;
                for (Rectangle other : occupied) {
                    if (candidate.intersects(other)) { overlaps = true; }
                }
                if (!overlaps) { chosen = candidate; break; }
            }
            if (chosen == null) { return; }
            occupied.add(chosen);
            int x = chosen.x;
            int y = chosen.y;
            g.setColor(new Color(255, 255, 255, 235));
            g.fillRoundRect(x, y, width, height, 8, 8);
            g.setColor(HUB_COLOR);
            g.drawString(label, x + 5, y + metrics.getAscent() + 2);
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
