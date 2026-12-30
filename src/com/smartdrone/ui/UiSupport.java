package com.smartdrone.ui;

import com.smartdrone.exception.DeliveryException;
import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

class UiSupport {
    interface Action {
        void run() throws DeliveryException;
    }

    static void perform(Component parent, Action action) {
        try {
            action.run();
        } catch (DeliveryException error) {
            JOptionPane.showMessageDialog(parent, error.getMessage(), "Cannot complete action",
                    JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(parent, "The action could not be completed.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static JPanel form(String[] labels, Component[] fields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints position = new GridBagConstraints();
        position.anchor = GridBagConstraints.WEST;
        position.insets = new Insets(6, 6, 6, 12);
        for (int i = 0; i < labels.length; i++) {
            position.gridx = 0;
            position.gridy = i;
            panel.add(new JLabel(labels[i]), position);
            position.gridx = 1;
            fields[i].setPreferredSize(new Dimension(300, 32));
            panel.add(fields[i], position);
        }
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(panel, BorderLayout.WEST);
        return wrapper;
    }

    static long selected(JComboBox<UiChoice> box) {
        UiChoice choice = (UiChoice) box.getSelectedItem();
        return choice == null ? 0 : choice.id;
    }

    static void choices(JComboBox<UiChoice> box, ArrayList<UiChoice> values) {
        boolean same = box.getItemCount() == values.size();
        if (same) {
            for (int i = 0; i < values.size(); i++) {
                UiChoice old = box.getItemAt(i);
                UiChoice value = values.get(i);
                if (old.id != value.id || !old.label.equals(value.label)) { same = false; }
            }
        }
        if (same) { return; }
        long selectedId = selected(box);
        box.removeAllItems();
        for (UiChoice value : values) {
            box.addItem(value);
            if (value.id == selectedId) { box.setSelectedItem(value); }
        }
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Smart Drone", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
