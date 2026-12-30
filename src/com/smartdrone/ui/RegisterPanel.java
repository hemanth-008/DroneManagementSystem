package com.smartdrone.ui;

import com.smartdrone.service.DeliveryService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

class RegisterPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField username = new JTextField(20);
    private final JTextField phone = new JTextField(20);

    RegisterPanel(MainFrame frame, DeliveryService service) {
        super(new BorderLayout());
        add(UiSupport.form(new String[]{"Username", "Phone (10 digits)"},
                new java.awt.Component[]{username, phone}), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save = new JButton("Create profile");
        save.addActionListener(event -> UiSupport.perform(this, () -> {
            long id = service.registerCustomer(username.getText(), phone.getText());
            username.setText("");
            phone.setText("");
            UiSupport.info(this, "Customer profile created.");
            frame.openProfile(id);
        }));
        JButton back = new JButton("Back");
        back.addActionListener(event -> frame.showLogin());
        buttons.add(back);
        buttons.add(save);
        add(buttons, BorderLayout.CENTER);
    }
}
