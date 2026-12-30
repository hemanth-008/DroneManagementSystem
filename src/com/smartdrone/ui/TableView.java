package com.smartdrone.ui;

import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.DroneStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Objects;
import java.awt.Component;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

class TableView extends JPanel {
    private static final long serialVersionUID = 1L;
    private final DefaultTableModel model;
    private final JTable table;
    private final JScrollPane scroll;

    TableView(String[] columns) {
        super(new BorderLayout());
        model = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);
    }

    long selectedId() {
        int row = table.getSelectedRow();
        if (row < 0 || model.getColumnCount() == 0) { return 0; }
        Object value = model.getValueAt(row, 0);
        return value instanceof Long ? (Long) value : 0;
    }

    void onSelection(Runnable action) {
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) { action.run(); }
        });
    }

    void batteryColumn(int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new BatteryRenderer());
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                boolean focus, int row, int column) {
            super.getTableCellRendererComponent(source, value, selected, focus, row, column);
            if (value instanceof DeliveryStatus || value instanceof DroneStatus) {
                setText(StatusPalette.label(value));
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(source.getFont().deriveFont(Font.BOLD, 13f));
                if (!selected) {
                    setForeground(StatusPalette.foreground(value));
                    setBackground(StatusPalette.background(value));
                }
            } else {
                setHorizontalAlignment(SwingConstants.LEADING);
                if (!selected) {
                    setForeground(source.getForeground());
                    setBackground(row % 2 == 1 ? new Color(245, 248, 251) : source.getBackground());
                }
            }
            return this;
        }
    }

    private static class BatteryRenderer extends JProgressBar implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        BatteryRenderer() {
            super(0, 100);
            setStringPainted(true);
        }

        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                boolean focus, int row, int column) {
            int percent = value instanceof Integer ? (Integer) value : 0;
            setValue(percent);
            setString(percent + "%");
            return this;
        }
    }

    void rows(ArrayList<Object[]> rows) {
        boolean same = model.getRowCount() == rows.size();
        if (same) {
            for (int row = 0; row < rows.size() && same; row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    if (!Objects.equals(model.getValueAt(row, col), rows.get(row)[col])) { same = false; }
                }
            }
        }
        if (same) { return; }
        long selected = selectedId();
        int vertical = scroll.getVerticalScrollBar().getValue();
        int horizontal = scroll.getHorizontalScrollBar().getValue();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
            if (selected != 0 && row[0] instanceof Long && ((Long) row[0]) == selected) {
                int index = model.getRowCount() - 1;
                table.setRowSelectionInterval(index, index);
            }
        }
        SwingUtilities.invokeLater(() -> {
            scroll.getVerticalScrollBar().setValue(vertical);
            scroll.getHorizontalScrollBar().setValue(horizontal);
        });
    }
}
