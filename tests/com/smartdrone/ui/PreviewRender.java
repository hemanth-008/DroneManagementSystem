package com.smartdrone.ui;

import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import com.smartdrone.storage.DataStore;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public class PreviewRender {
    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("build"));
        DeliveryService service = new DeliveryService(new DataStore(), null, 2);
        long customer = service.registerCustomer("preview", "1234567890");
        long route = service.addRoute("Kompally", 2);
        long secondRoute = service.addRoute("Suchitra", 3);
        service.addRoute("Alwal", 4);
        service.addRoute("Bowenpally", 5);
        service.addRoute("Medchal", 6);
        service.addDrone("Light 1", "Light");
        service.addDrone("Light 2", "Light");
        service.addDrone("Heavy 1", "Heavy");
        long first = service.book(customer, route, 1, "Books");
        long second = service.book(customer, secondRoute, 8, "Parcel");
        service.dispatch();
        service.startFlight(first);
        service.startFlight(second);
        service.flightTick(first);
        service.flightTick(first);
        for (int i = 0; i < 8; i++) { service.flightTick(second); }
        service.book(customer, route, 8, "Waiting");
        Snapshot snapshot = service.snapshot();
        SwingUtilities.invokeAndWait(() -> {
            UiStyle.setReadableFonts();
            AdminPanel admin = new AdminPanel(service);
            admin.refresh(snapshot);
            render(admin, 1050, 700, Path.of("build", "dashboard-preview.png"));
            LiveMapPanel map = new LiveMapPanel();
            map.update(snapshot);
            render(map, 1050, 500, Path.of("build", "map-preview.png"));
            find(map, JList.class).setSelectedIndex(0);
            render(map, 1050, 500, Path.of("build", "map-selected-preview.png"));
            CustomerPanel customerPanel = new CustomerPanel(service);
            customerPanel.setCustomer(customer, "preview");
            customerPanel.refresh(snapshot);
            find(customerPanel, JTabbedPane.class).setSelectedIndex(1);
            JTable table = find(customerPanel, JTable.class);
            table.setRowSelectionInterval(0, 0);
            render(customerPanel, 1050, 700, Path.of("build", "tracker-preview.png"));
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

    private static void render(JPanel panel, int width, int height, Path file) {
        panel.addNotify();
        panel.setSize(width, height);
        layout(panel);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            panel.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException error) {
            throw new IllegalStateException("Could not write the preview image.", error);
        } finally {
            panel.removeNotify();
        }
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) { layout((Container) child); }
        }
    }
}
