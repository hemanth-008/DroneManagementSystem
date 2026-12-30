package com.smartdrone.ui;

import com.smartdrone.model.User;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

class LoginPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JComboBox<UiChoice> profiles = new JComboBox<UiChoice>();

    LoginPanel(MainFrame frame) {
        super(new GridBagLayout());
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("Smart Drone Delivery");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));
        card.add(title, BorderLayout.NORTH);
        JPanel center = new JPanel(new GridLayout(0, 1, 8, 10));
        center.add(new JLabel("Select a local demo profile"));
        center.add(profiles);
        center.add(new JLabel("Profiles are for classroom demonstration only."));
        JButton login = new JButton("Open profile");
        login.addActionListener(event -> {
            long id = UiSupport.selected(profiles);
            if (id != 0) { frame.openProfile(id); }
        });
        center.add(login);
        JButton register = new JButton("Register customer");
        register.addActionListener(event -> frame.showRegister());
        center.add(register);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(center, BorderLayout.NORTH);
        wrapper.setPreferredSize(new Dimension(400, 230));
        card.add(wrapper, BorderLayout.CENTER);
        add(card);
    }

    void refresh(Snapshot snapshot) {
        ArrayList<UiChoice> values = new ArrayList<UiChoice>();
        for (User user : snapshot.users) {
            values.add(new UiChoice(user.getId(), user.getUsername() + " - " + user.getRole()));
        }
        UiSupport.choices(profiles, values);
    }
}
