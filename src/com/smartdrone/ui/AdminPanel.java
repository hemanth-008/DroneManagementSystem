package com.smartdrone.ui;

import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

class AdminPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final DroneTab drones;
    private final CustomerTab customers;
    private final DeliveryTab deliveries;
    private final RouteTab routes;
    private final ReportsTab reports = new ReportsTab();
    private final LiveMapPanel map = new LiveMapPanel();

    AdminPanel(DeliveryService service) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel title = new JLabel("Administration");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);
        drones = new DroneTab(service);
        customers = new CustomerTab(service);
        deliveries = new DeliveryTab(service);
        routes = new RouteTab(service);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Drones", drones);
        tabs.addTab("Customers", customers);
        tabs.addTab("Deliveries", deliveries);
        tabs.addTab("Routes", routes);
        tabs.addTab("Reports", reports);
        tabs.addTab("Live Map", map);
        add(tabs, BorderLayout.CENTER);
    }

    void refresh(Snapshot snapshot) {
        drones.refresh(snapshot);
        customers.refresh(snapshot);
        deliveries.refresh(snapshot);
        routes.refresh(snapshot);
        reports.refresh(snapshot);
        map.update(snapshot);
    }
}
