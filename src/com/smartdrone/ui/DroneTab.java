package com.smartdrone.ui;

import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

class DroneTab extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient DeliveryService service;
    private final TableView table = new TableView(new String[]{"ID", "Name", "Capacity kg", "Battery", "Status"});
    private transient Snapshot current = new Snapshot();

    DroneTab(DeliveryService service) {
        super(new BorderLayout(6, 6));
        this.service = service;
        table.batteryColumn(3);
        add(table, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        add.addActionListener(event -> addDrone());
        JButton edit = new JButton("Edit name");
        edit.addActionListener(event -> editDrone());
        JButton delete = new JButton("Delete");
        delete.addActionListener(event -> {
            if (UiSupport.confirm(this, "Delete the selected drone?")) {
                UiSupport.perform(this, () -> service.deleteDrone(table.selectedId()));
            }
        });
        JButton maintenance = new JButton("Toggle maintenance");
        maintenance.addActionListener(event -> UiSupport.perform(this, () -> {
            Drone drone = selectedDrone();
            service.setMaintenance(table.selectedId(), drone == null || drone.getStatus() != DroneStatus.MAINTENANCE);
        }));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(maintenance);
        add(buttons, BorderLayout.SOUTH);
    }

    private Drone selectedDrone() {
        for (Drone drone : current.drones) {
            if (drone.getId() == table.selectedId()) { return drone; }
        }
        return null;
    }

    private void addDrone() {
        String name = JOptionPane.showInputDialog(this, "Drone name");
        if (name == null) { return; }
        String[] types = {"Light", "Medium", "Heavy"};
        String type = (String) JOptionPane.showInputDialog(this, "Drone type", "Add drone",
                JOptionPane.PLAIN_MESSAGE, null, types, types[0]);
        if (type != null) { UiSupport.perform(this, () -> service.addDrone(name, type)); }
    }

    private void editDrone() {
        Drone drone = selectedDrone();
        if (drone == null) { UiSupport.info(this, "Select a drone first."); return; }
        String name = JOptionPane.showInputDialog(this, "Drone name", drone.getName());
        if (name != null) { UiSupport.perform(this, () -> service.renameDrone(drone.getId(), name)); }
    }

    void refresh(Snapshot snapshot) {
        current = snapshot;
        ArrayList<Object[]> rows = new ArrayList<Object[]>();
        for (Drone drone : snapshot.drones) {
            rows.add(new Object[]{drone.getId(), drone.getName(), drone.getCapacity(),
                    (int) Math.round(drone.getBattery()), drone.getStatus()});
        }
        table.rows(rows);
    }
}
