package com.smartdrone.ui;

import com.smartdrone.service.DeliveryService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

class RegisterPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField username = new JTextField(20);
    private final JTextField phone = new JTextField(20);

    RegisterPanel(MainFrame frame, DeliveryService service) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Register customer");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout());
        content.add(UiSupport.form(new String[]{"Username", "Phone (10 digits)"},
                new java.awt.Component[]{username, phone}), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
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
        content.add(buttons, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }
}
