package com.smartdrone.ui;

import com.smartdrone.model.Delivery;
import com.smartdrone.model.DeliveryStatus;
import com.smartdrone.model.Route;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.InputValues;
import com.smartdrone.service.Snapshot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

class CustomerPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient DeliveryService service;
    private final JLabel heading = new JLabel();
    private final JComboBox<UiChoice> routes = new JComboBox<UiChoice>();
    private final JTextField weight = new JTextField(18);
    private final JTextField description = new JTextField(18);
    private final JComboBox<String> filter = new JComboBox<String>(new String[]{"All", "Active", "History"});
    private final TableView table = new TableView(new String[]{"ID", "Destination", "kg", "Description", "Status"});
    private final JProgressBar progress = new JProgressBar(0, 100);
    private final LiveMapPanel map = new LiveMapPanel();
    private transient Snapshot current = new Snapshot();
    private long customerId;

    CustomerPanel(DeliveryService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        add(heading, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        JPanel booking = new JPanel(new BorderLayout());
        booking.add(UiSupport.form(new String[]{"Route", "Weight (kg)", "Description"},
                new java.awt.Component[]{routes, weight, description}), BorderLayout.NORTH);
        JButton book = new JButton("Book delivery");
        book.addActionListener(event -> UiSupport.perform(this, () -> {
            double kg = InputValues.positiveNumber(weight.getText(), "Weight");
            long id = service.book(customerId, UiSupport.selected(routes), kg, description.getText());
            weight.setText("");
            description.setText("");
            UiSupport.info(this, "Delivery #" + id + " was booked.");
        }));
        JPanel bookButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bookButtons.setLayout(new FlowLayout(FlowLayout.LEFT, 24, 8));
        bookButtons.add(book);
        booking.add(bookButtons, BorderLayout.CENTER);
        tabs.addTab("New Delivery", booking);
        JPanel history = new JPanel(new BorderLayout(6, 6));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Show"));
        top.add(filter);
        history.add(top, BorderLayout.NORTH);
        history.add(table, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        progress.setStringPainted(true);
        bottom.add(progress, BorderLayout.CENTER);
        JButton cancel = new JButton("Cancel queued delivery");
        cancel.addActionListener(event -> UiSupport.perform(this,
                () -> service.cancel(customerId, table.selectedId())));
        bottom.add(cancel, BorderLayout.EAST);
        history.add(bottom, BorderLayout.SOUTH);
        table.onSelection(() -> updateProgress());
        filter.addActionListener(event -> renderRows());
        tabs.addTab("My Deliveries", history);
        tabs.addTab("Live Map", map);
        add(tabs, BorderLayout.CENTER);
    }

    void setCustomer(long id, String name) {
        customerId = id;
        heading.setText("Customer: " + name);
    }

    void refresh(Snapshot snapshot) {
        current = snapshot;
        ArrayList<UiChoice> choices = new ArrayList<UiChoice>();
        for (Route route : snapshot.routes) { choices.add(new UiChoice(route.getId(), route.toString())); }
        UiSupport.choices(routes, choices);
        renderRows();
        map.update(snapshot);
    }

    private void renderRows() {
        ArrayList<Object[]> rows = new ArrayList<Object[]>();
        String selected = (String) filter.getSelectedItem();
        for (Delivery delivery : current.deliveries) {
            if (delivery.getCustomerId() != customerId) { continue; }
            if ("Active".equals(selected) && !delivery.isActive()) { continue; }
            if ("History".equals(selected) && delivery.isActive()) { continue; }
            rows.add(new Object[]{delivery.getId(), delivery.getDestination(), delivery.getParcel().getWeight(),
                    delivery.getParcel().getDescription(), delivery.getStatus()});
        }
        table.rows(rows);
        updateProgress();
    }

    private void updateProgress() {
        long id = table.selectedId();
        int percent = 0;
        for (Delivery delivery : current.deliveries) {
            if (delivery.getId() == id) {
                if (delivery.getStatus() == DeliveryStatus.DELIVERED) { percent = 100; }
                else if (delivery.getLegTicks() > 0) {
                    percent = Math.min(100, delivery.getElapsedTicks() * 100 / delivery.getLegTicks());
                }
            }
        }
        progress.setValue(percent);
    }
}
