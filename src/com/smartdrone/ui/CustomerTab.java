package com.smartdrone.ui;

import com.smartdrone.model.Customer;
import com.smartdrone.model.User;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JPanel;

class CustomerTab extends JPanel {
    private static final long serialVersionUID = 1L;
    private final TableView table = new TableView(new String[]{"ID", "Username", "Phone"});

    CustomerTab(DeliveryService service) {
        super(new BorderLayout(6, 6));
        add(table, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton delete = new JButton("Delete customer");
        delete.addActionListener(event -> {
            if (UiSupport.confirm(this, "Delete the selected customer?")) {
                UiSupport.perform(this, () -> service.deleteCustomer(table.selectedId()));
            }
        });
        buttons.add(delete);
        add(buttons, BorderLayout.SOUTH);
    }

    void refresh(Snapshot snapshot) {
        ArrayList<Object[]> rows = new ArrayList<Object[]>();
        for (User user : snapshot.users) {
            if (user instanceof Customer) {
                rows.add(new Object[]{user.getId(), user.getUsername(), user.getPhone()});
            }
        }
        table.rows(rows);
    }
}
