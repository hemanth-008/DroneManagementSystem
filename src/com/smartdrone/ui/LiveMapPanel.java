package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.Route;
import com.smartdrone.service.Snapshot;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

class LiveMapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color BACKGROUND = new Color(239, 246, 244);
    private static final Color GRID = new Color(222, 234, 230);
    private static final Color RING = new Color(194, 213, 207);
    private static final Color ROUTE = new Color(112, 145, 139);
    private static final Color INK = new Color(30, 72, 108);
    private static final Color AVAILABLE = new Color(40, 132, 82);
    private static final Color BUSY = new Color(210, 89, 30);
    private static final Color CHARGING = new Color(164, 116, 10);
    private static final Color MAINTENANCE = new Color(105, 113, 120);
    private transient Snapshot snapshot = new Snapshot();
    private transient Map<Long, Delivery> deliveriesById = new HashMap<>();
    private final DefaultListModel<Drone> fleet = new DefaultListModel<>();
    private final JList<Drone> list = new JList<>(fleet);
    private final JLabel flightCount = new JLabel("0 flights");
    private final JLabel detail = new JLabel("Select a drone for details");
    private final MapCanvas canvas = new MapCanvas();
    private long selectedDroneId;
    private boolean updatingFleet;

    LiveMapPanel() {
        super(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel header = new JPanel(new BorderLayout(8, 4));
        JLabel title = new JLabel("Live flight map");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        header.add(title, BorderLayout.WEST);
        flightCount.setForeground(INK);
        header.add(flightCount, BorderLayout.EAST);
        JPanel legend = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 2));
        legend.add(legend("Available", AVAILABLE));
        legend.add(legend("In flight", BUSY));
        legend.add(legend("Charging", CHARGING));
        legend.add(legend("Maintenance", MAINTENANCE));
        header.add(legend, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);

        JPanel sidebar = new JPanel(new BorderLayout(0, 8));
        sidebar.setPreferredSize(new Dimension(220, 0));
        JLabel heading = new JLabel("Fleet status");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 17f));
        sidebar.add(heading, BorderLayout.NORTH);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new FleetRenderer());
        list.setFixedCellHeight(65);
        list.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !updatingFleet) {
                Drone selected = list.getSelectedValue();
                selectedDroneId = selected == null ? 0 : selected.getId();
                updateDetail();
                canvas.repaint();
            }
        });
        sidebar.add(new JScrollPane(list), BorderLayout.CENTER);
        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 5));
        controls.add(detail);
        JButton showAll = new JButton("Show all drones");
        showAll.addActionListener(event -> list.clearSelection());
        controls.add(showAll);
        sidebar.add(controls, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.EAST);
    }

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        deliveriesById = new HashMap<>();
        for (Delivery delivery : snapshot.deliveries) { deliveriesById.put(delivery.getId(), delivery); }
        updatingFleet = true;
        try {
            boolean sameOrder = fleet.size() == snapshot.drones.size();
            for (int i = 0; sameOrder && i < fleet.size(); i++) {
                sameOrder = fleet.get(i).getId() == snapshot.drones.get(i).getId();
            }
            if (!sameOrder) {
                fleet.clear();
                for (Drone drone : snapshot.drones) { fleet.addElement(drone); }
            } else {
                for (int i = 0; i < fleet.size(); i++) {
                    Drone old = fleet.get(i);
                    Drone next = snapshot.drones.get(i);
                    if (!old.getName().equals(next.getName()) || old.getStatus() != next.getStatus()
                            || Double.compare(old.getBattery(), next.getBattery()) != 0
                            || old.getDeliveryId() != next.getDeliveryId()) {
                        fleet.set(i, next);
                    }
                }
            }
            int selectedIndex = -1;
            int flying = 0;
            for (int i = 0; i < fleet.size(); i++) {
                Drone drone = fleet.get(i);
                if (drone.getId() == selectedDroneId) { selectedIndex = i; }
                if (drone.getStatus() == DroneStatus.BUSY) { flying++; }
            }
            if (selectedIndex < 0) {
                selectedDroneId = 0;
                list.clearSelection();
            } else if (list.getSelectedIndex() != selectedIndex) {
                list.setSelectedIndex(selectedIndex);
            }
            flightCount.setText(flying + (flying == 1 ? " flight" : " flights"));
        } finally {
            updatingFleet = false;
        }
        updateDetail();
        canvas.repaint();
    }

    private void updateDetail() {
        Drone drone = selectedDrone();
        String text = "Select a drone for details";
        if (drone != null) {
            Delivery delivery = findDelivery(drone.getDeliveryId());
            if (drone.getStatus() == DroneStatus.BUSY && delivery != null) {
                text = (isReturning(delivery) ? "Returning from " : "Flying to ") + delivery.getDestination();
            } else {
                text = StatusPalette.label(drone.getStatus()) + " at hub";
            }
        }
        detail.setText(text);
        detail.setToolTipText(text);
    }

    private Drone selectedDrone() {
        for (Drone drone : snapshot.drones) {
            if (drone.getId() == selectedDroneId) { return drone; }
        }
        return null;
    }

    private Delivery findDelivery(long id) {
        return deliveriesById.get(id);
    }

    static boolean isReturning(Delivery delivery) {
        return delivery.getLegTicks() > 0 && delivery.getElapsedTicks() >= delivery.getLegTicks();
    }

    static double flightFraction(Delivery delivery) {
        if (delivery.getLegTicks() <= 0) { return 0; }
        double leg = (double) delivery.getElapsedTicks() / delivery.getLegTicks();
        return Math.max(0, Math.min(1, leg <= 1 ? leg : 2 - leg));
    }

    private static Point project(Point hub, int radius, double distance, double max, int index, int count) {
        double angle = -Math.PI / 2 + index * 2 * Math.PI / Math.max(1, count);
        double length = radius * (distance / Math.max(1, max));
        return new Point(hub.x + (int) Math.round(length * Math.cos(angle)),
                hub.y + (int) Math.round(length * Math.sin(angle)));
    }

    private static Color droneColor(DroneStatus status) {
        return switch (status) {
            case AVAILABLE -> AVAILABLE;
            case BUSY -> BUSY;
            case CHARGING -> CHARGING;
            case MAINTENANCE -> MAINTENANCE;
        };
    }

    private static JLabel legend(String text, Color color) {
        JLabel label = new JLabel(text, new DotIcon(color), JLabel.LEADING);
        label.setIconTextGap(5);
        return label;
    }

    private record DotIcon(Color color) implements Icon {
        public int getIconWidth() { return 12; }
        public int getIconHeight() { return 12; }
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            graphics.setColor(color);
            graphics.fillOval(x + 1, y + 1, 10, 10);
        }
    }

    private static class FleetRenderer extends JPanel implements javax.swing.ListCellRenderer<Drone> {
        private static final long serialVersionUID = 1L;
        private final JLabel name = new JLabel();
        private final JLabel status = new JLabel();
        private final JProgressBar battery = new JProgressBar(0, 100);

        FleetRenderer() {
            super(new BorderLayout(0, 3));
            setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
            JPanel labels = new JPanel(new BorderLayout(4, 0));
            labels.setOpaque(false);
            name.setFont(name.getFont().deriveFont(Font.BOLD));
            labels.add(name, BorderLayout.WEST);
            labels.add(status, BorderLayout.EAST);
            add(labels, BorderLayout.CENTER);
            battery.setStringPainted(true);
            battery.setPreferredSize(new Dimension(0, 17));
            add(battery, BorderLayout.SOUTH);
        }

        public Component getListCellRendererComponent(JList<? extends Drone> source, Drone drone,
                int index, boolean selected, boolean focus) {
            setBackground(selected ? new Color(222, 235, 250) : source.getBackground());
            name.setText(drone.getName());
            status.setText(StatusPalette.label(drone.getStatus()));
            status.setForeground(droneColor(drone.getStatus()));
            int percent = (int) Math.round(drone.getBattery());
            battery.setValue(percent);
            battery.setString(percent + "% battery");
            battery.setForeground(percent < 25 ? StatusPalette.RED : percent < 50 ? CHARGING : AVAILABLE);
            return this;
        }
    }

    private record MapRoute(long id, String name, double distance) { }
    private record Flight(Drone drone, Delivery delivery, Point position, Point end, boolean returning) { }
    private record Scene(Point hub, int radius, double maximum, List<MapRoute> routes,
            List<Point> destinations, List<Flight> flights, Map<Long, Point> drones) { }

    private Scene scene(int width, int height) {
        Point hub = new Point(width / 2, height / 2);
        int radius = Math.max(12, Math.min(width / 2 - 65, height / 2 - 38));
        Map<Long, MapRoute> routesById = new LinkedHashMap<>();
        for (Route route : snapshot.routes) {
            routesById.put(route.getId(), new MapRoute(route.getId(), route.getDestination(), route.getDistance()));
        }
        for (Drone drone : snapshot.drones) {
            Delivery delivery = findDelivery(drone.getDeliveryId());
            if (drone.getStatus() == DroneStatus.BUSY && delivery != null) {
                routesById.putIfAbsent(delivery.getRouteId(),
                        new MapRoute(delivery.getRouteId(), delivery.getDestination(), delivery.getDistance()));
            }
        }
        List<MapRoute> routes = new ArrayList<>(routesById.values());
        double maximum = 1;
        for (MapRoute route : routes) { maximum = Math.max(maximum, route.distance()); }
        for (Drone drone : snapshot.drones) {
            Delivery delivery = findDelivery(drone.getDeliveryId());
            if (drone.getStatus() == DroneStatus.BUSY && delivery != null) {
                maximum = Math.max(maximum, delivery.getDistance());
            }
        }
        List<Point> destinations = new ArrayList<>();
        Map<Long, Integer> indices = new LinkedHashMap<>();
        for (int i = 0; i < routes.size(); i++) {
            MapRoute route = routes.get(i);
            indices.put(route.id(), i);
            destinations.add(project(hub, radius, route.distance(), maximum, i, routes.size()));
        }
        List<Flight> flights = new ArrayList<>();
        Map<Long, Point> drones = new LinkedHashMap<>();
        int docked = 0;
        for (Drone drone : snapshot.drones) {
            Delivery delivery = findDelivery(drone.getDeliveryId());
            Integer index = delivery == null ? null : indices.get(delivery.getRouteId());
            if (drone.getStatus() == DroneStatus.BUSY && delivery != null && index != null) {
                Point end = project(hub, radius, delivery.getDistance(), maximum, index, routes.size());
                double fraction = flightFraction(delivery);
                Point position = new Point((int) Math.round(hub.x + (end.x - hub.x) * fraction),
                        (int) Math.round(hub.y + (end.y - hub.y) * fraction));
                flights.add(new Flight(drone, delivery, position, end, isReturning(delivery)));
                drones.put(drone.getId(), position);
            } else {
                double angle = docked++ * 2 * Math.PI / Math.max(8, snapshot.drones.size());
                drones.put(drone.getId(), new Point(hub.x + (int) (27 * Math.cos(angle)),
                        hub.y + (int) (27 * Math.sin(angle))));
            }
        }
        return new Scene(hub, radius, maximum, routes, destinations, flights, drones);
    }

    private class MapCanvas extends JPanel {
        private static final long serialVersionUID = 1L;

        MapCanvas() {
            setFont(new JLabel().getFont());
            setToolTipText("Flight map");
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent event) {
                    long id = nearestDrone(scene(getWidth(), getHeight()), event.getPoint());
                    for (int i = 0; id != 0 && i < fleet.size(); i++) {
                        if (fleet.get(i).getId() == id) { list.setSelectedIndex(i); break; }
                    }
                }
            });
        }

        public String getToolTipText(MouseEvent event) {
            Scene scene = scene(getWidth(), getHeight());
            long id = nearestDrone(scene, event.getPoint());
            for (Drone drone : snapshot.drones) {
                if (drone.getId() == id) {
                    return drone.getName() + " | " + StatusPalette.label(drone.getStatus())
                            + " | " + Math.round(drone.getBattery()) + "%";
                }
            }
            for (int i = 0; i < scene.destinations().size(); i++) {
                if (scene.destinations().get(i).distance(event.getPoint()) <= 12) {
                    MapRoute route = scene.routes().get(i);
                    return route.name() + " | " + format(route.distance()) + " km";
                }
            }
            return "Schematic view of routes from the hub";
        }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(BACKGROUND);
                g.fillRect(0, 0, getWidth(), getHeight());
                if (getWidth() < 50 || getHeight() < 50) { return; }
                Scene scene = scene(getWidth(), getHeight());
                drawGrid(g, scene);
                Point hub = scene.hub();
                for (Point end : scene.destinations()) {
                    g.setColor(ROUTE);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawLine(hub.x, hub.y, end.x, end.y);
                    g.fillOval(end.x - 5, end.y - 5, 10, 10);
                }
                for (Flight flight : scene.flights()) {
                    if (flight.drone().getId() == selectedDroneId) {
                        g.setColor(StatusPalette.BLUE);
                        g.setStroke(new BasicStroke(3f));
                        g.drawLine(hub.x, hub.y, flight.end().x, flight.end().y);
                    }
                }
                g.setColor(INK);
                g.setStroke(new BasicStroke(2f));
                g.drawOval(hub.x - 12, hub.y - 12, 24, 24);
                g.fillOval(hub.x - 8, hub.y - 8, 16, 16);
                FontMetrics metrics = g.getFontMetrics();
                List<Rectangle> occupied = new ArrayList<>();
                occupied.add(new Rectangle(hub.x - 14, hub.y - 14, 28, 28));
                for (Point end : scene.destinations()) { occupied.add(new Rectangle(end.x - 7, end.y - 7, 14, 14)); }
                for (Point point : scene.drones().values()) { occupied.add(new Rectangle(point.x - 9, point.y - 9, 18, 18)); }
                drawLabel(g, "Hub", hub, occupied, true);
                for (int i = 0; i < scene.routes().size(); i++) {
                    MapRoute route = scene.routes().get(i);
                    drawLabel(g, route.name() + " (" + format(route.distance()) + " km)",
                            scene.destinations().get(i), occupied, false);
                }
                for (Drone drone : snapshot.drones) {
                    Point point = scene.drones().get(drone.getId());
                    if (point == null) { continue; }
                    g.setColor(droneColor(drone.getStatus()));
                    if (drone.getStatus() != DroneStatus.BUSY) { g.fillOval(point.x - 5, point.y - 5, 10, 10); }
                    if (drone.getId() == selectedDroneId) {
                        g.setStroke(new BasicStroke(2f));
                        g.drawOval(point.x - 10, point.y - 10, 20, 20);
                    }
                }
                for (Flight flight : scene.flights()) {
                    Point target = flight.returning() ? hub : flight.end();
                    g.setColor(flight.drone().getId() == selectedDroneId ? StatusPalette.BLUE : BUSY);
                    drawArrow(g, flight.position(), target);
                }
                for (Flight flight : scene.flights()) {
                    drawLabel(g, flight.drone().getName() + " | " + Math.round(flight.drone().getBattery()) + "%",
                            flight.position(), occupied, true);
                }
                g.setColor(INK);
                g.setFont(getFont().deriveFont(11f));
                g.drawString("Schematic view | Ring interval " + format(scene.maximum() / 3) + " km",
                        8, getHeight() - 8);
                g.setFont(metrics.getFont());
            } finally {
                g.dispose();
            }
        }

        private void drawGrid(Graphics2D g, Scene scene) {
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            for (int x = 0; x < getWidth(); x += 32) { g.drawLine(x, 0, x, getHeight()); }
            for (int y = 0; y < getHeight(); y += 32) { g.drawLine(0, y, getWidth(), y); }
            g.setColor(RING);
            for (int i = 1; i <= 3; i++) {
                int r = scene.radius() * i / 3;
                g.drawOval(scene.hub().x - r, scene.hub().y - r, 2 * r, 2 * r);
            }
        }

        private void drawLabel(Graphics2D g, String text, Point point, List<Rectangle> occupied, boolean pill) {
            FontMetrics metrics = g.getFontMetrics();
            int width = metrics.stringWidth(text) + 10;
            int height = metrics.getHeight() + 4;
            boolean hub = "Hub".equals(text);
            int gap = hub ? 19 : 10;
            int[] xs = {point.x + gap, point.x - width - gap, point.x + gap, point.x - width - gap,
                    point.x - width / 2, point.x - width / 2};
            int[] ys = {point.y - height - 5, point.y - height - 5, point.y + 5, point.y + 5,
                    point.y + (hub ? 40 : 14), point.y - height - (hub ? 40 : 14)};
            for (int i = 0; i < xs.length; i++) {
                Rectangle label = new Rectangle(xs[i], ys[i], width, height);
                if (label.x < 2 || label.y < 2 || label.getMaxX() > getWidth() - 2
                        || label.getMaxY() > getHeight() - 22) { continue; }
                boolean collision = false;
                for (Rectangle other : occupied) { if (label.intersects(other)) { collision = true; break; } }
                if (collision) { continue; }
                occupied.add(label);
                g.setColor(pill ? Color.WHITE : new Color(239, 246, 244, 235));
                g.fillRoundRect(label.x, label.y, width, height, pill ? 10 : 4, pill ? 10 : 4);
                g.setColor(INK);
                g.drawString(text, label.x + 5, label.y + metrics.getAscent() + 2);
                return;
            }
        }

        private void drawArrow(Graphics2D g, Point point, Point target) {
            double angle = Math.atan2(target.y - point.y, target.x - point.x);
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(point.x + 10 * Math.cos(angle), point.y + 10 * Math.sin(angle));
            arrow.lineTo(point.x - 6 * Math.cos(angle) - 5 * Math.sin(angle),
                    point.y - 6 * Math.sin(angle) + 5 * Math.cos(angle));
            arrow.lineTo(point.x - 3 * Math.cos(angle), point.y - 3 * Math.sin(angle));
            arrow.lineTo(point.x - 6 * Math.cos(angle) + 5 * Math.sin(angle),
                    point.y - 6 * Math.sin(angle) - 5 * Math.cos(angle));
            arrow.closePath();
            g.fill(arrow);
        }
    }

    private static long nearestDrone(Scene scene, Point point) {
        long nearest = 0;
        double distance = 13;
        for (Map.Entry<Long, Point> entry : scene.drones().entrySet()) {
            double candidate = entry.getValue().distance(point);
            if (candidate < distance) { distance = candidate; nearest = entry.getKey(); }
        }
        return nearest;
    }

    private static String format(double value) { return new DecimalFormat("0.##").format(value); }
}
