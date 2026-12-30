package com.smartdrone.ui;

import com.smartdrone.model.Route;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.InputValues;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

class RouteTab extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient DeliveryService service;
    private final TableView table = new TableView(new String[]{"ID", "Destination", "Distance km"});
    private transient Snapshot current = new Snapshot();

    RouteTab(DeliveryService service) {
        super(new BorderLayout(6, 6));
        this.service = service;
        add(table, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        add.addActionListener(event -> edit(false));
        JButton edit = new JButton("Edit");
        edit.addActionListener(event -> edit(true));
        JButton delete = new JButton("Delete");
        delete.addActionListener(event -> {
            if (UiSupport.confirm(this, "Delete the selected route?")) {
                UiSupport.perform(this, () -> service.deleteRoute(table.selectedId()));
            }
        });
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        add(buttons, BorderLayout.SOUTH);
    }

    private void edit(boolean existing) {
        long id = table.selectedId();
        String name = "";
        String distance = "";
        if (existing) {
            for (Route route : current.routes) {
                if (route.getId() == id) {
                    name = route.getDestination();
                    distance = String.valueOf(route.getDistance());
                }
            }
            if (id == 0) { UiSupport.info(this, "Select a route first."); return; }
        }
        name = JOptionPane.showInputDialog(this, "Destination", name);
        if (name == null) { return; }
        distance = JOptionPane.showInputDialog(this, "Distance in km", distance);
        if (distance == null) { return; }
        String finalName = name;
        String finalDistance = distance;
        UiSupport.perform(this, () -> {
            double km = InputValues.positiveNumber(finalDistance, "Distance");
            if (existing) { service.editRoute(id, finalName, km); }
            else { service.addRoute(finalName, km); }
        });
    }

    void refresh(Snapshot snapshot) {
        current = snapshot;
        ArrayList<Object[]> rows = new ArrayList<Object[]>();
        for (Route route : snapshot.routes) {
            rows.add(new Object[]{route.getId(), route.getDestination(), route.getDistance()});
        }
        table.rows(rows);
    }
}
