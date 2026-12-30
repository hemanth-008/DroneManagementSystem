package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.Drone;
import com.smartdrone.model.DroneStatus;
import com.smartdrone.model.User;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

class DeliveryTab extends JPanel {
    private static final long serialVersionUID = 1L;
    private final TableView table = new TableView(new String[]{"ID", "Customer", "Destination", "kg", "Drone ID", "Status"});
    private final JComboBox<UiChoice> drones = new JComboBox<UiChoice>();
    private final JCheckBox pause = new JCheckBox("Pause automatic dispatch");

    DeliveryTab(DeliveryService service) {
        super(new BorderLayout(6, 6));
        add(table, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pause.setToolTipText("Pause to select and assign a queued delivery manually.");
        pause.addActionListener(event -> service.setDispatchPaused(pause.isSelected()));
        buttons.add(pause);
        buttons.add(new JLabel("Available drone"));
        buttons.add(drones);
        JButton assign = new JButton("Assign selected delivery");
        assign.addActionListener(event -> UiSupport.perform(this,
                () -> service.manualAssign(table.selectedId(), UiSupport.selected(drones))));
        buttons.add(assign);
        add(buttons, BorderLayout.SOUTH);
    }

    void refresh(Snapshot snapshot) {
        pause.setSelected(snapshot.dispatchPaused);
        ArrayList<Object[]> rows = new ArrayList<Object[]>();
        for (Delivery delivery : snapshot.deliveries) {
            String name = "Deleted #" + delivery.getCustomerId();
            for (User user : snapshot.users) {
                if (user.getId() == delivery.getCustomerId()) { name = user.getUsername(); }
            }
            String drone = delivery.getDroneId() == 0 ? "-" : String.valueOf(delivery.getDroneId());
            rows.add(new Object[]{delivery.getId(), name, delivery.getDestination(),
                    delivery.getParcel().getWeight(), drone, delivery.getStatus()});
        }
        table.rows(rows);
        ArrayList<UiChoice> choices = new ArrayList<UiChoice>();
        for (Drone drone : snapshot.drones) {
            if (drone.getStatus() == DroneStatus.AVAILABLE) {
                choices.add(new UiChoice(drone.getId(), drone.getName()));
            }
        }
        UiSupport.choices(drones, choices);
    }
}
