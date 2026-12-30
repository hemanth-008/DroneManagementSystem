package com.smartdrone.ui;

import com.smartdrone.model.Admin;
import com.smartdrone.model.User;
import com.smartdrone.service.DataChangeListener;
import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Snapshot;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class MainFrame extends JFrame implements DataChangeListener {
    private static final long serialVersionUID = 1L;
    private final transient DeliveryService service;
    private final transient Runnable shutdown;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final LoginPanel login;
    private final RegisterPanel register;
    private final CustomerPanel customer;
    private final AdminPanel admin;
    private final JMenuItem logout = new JMenuItem("Logout");
    private String currentCard = "Login";
    private boolean saveErrorShown;

    public MainFrame(DeliveryService service, Runnable shutdown) {
        super("Smart Drone Delivery Management");
        this.service = service;
        this.shutdown = shutdown;
        login = new LoginPanel(this);
        register = new RegisterPanel(this, service);
        customer = new CustomerPanel(service);
        admin = new AdminPanel(service);
        body.add(login, "Login");
        body.add(register, "Register");
        body.add(customer, "Customer");
        body.add(admin, "Admin");
        setContentPane(body);
        JMenuBar bar = new JMenuBar();
        JMenu session = new JMenu("Session");
        logout.addActionListener(event -> showLogin());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(event -> close());
        session.add(logout);
        session.add(exit);
        bar.add(session);
        setJMenuBar(bar);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent event) { close(); }
        });
        setMinimumSize(new Dimension(800, 540));
        setSize(1050, 700);
        setLocationRelativeTo(null);
        service.setListener(this);
        showLogin();
    }

    void showLogin() {
        currentCard = "Login";
        cards.show(body, currentCard);
        logout.setEnabled(false);
        refresh();
    }

    void showRegister() {
        currentCard = "Register";
        cards.show(body, currentCard);
        logout.setEnabled(false);
    }

    void openProfile(long id) {
        Snapshot snapshot = service.snapshot();
        for (User user : snapshot.users) {
            if (user.getId() == id) {
                if (user instanceof Admin) {
                    currentCard = "Admin";
                } else {
                    currentCard = "Customer";
                    customer.setCustomer(id, user.getUsername());
                }
                cards.show(body, currentCard);
                logout.setEnabled(true);
                refresh();
                return;
            }
        }
        showLogin();
        UiSupport.info(this, "That profile no longer exists.");
    }

    private void refresh() {
        Snapshot snapshot = service.snapshot();
        if ("Login".equals(currentCard)) { login.refresh(snapshot); }
        if ("Customer".equals(currentCard)) { customer.refresh(snapshot); }
        if ("Admin".equals(currentCard)) { admin.refresh(snapshot); }
    }

    public void dataChanged() {
        SwingUtilities.invokeLater(() -> refresh());
    }

    public void saveFailed(String message) {
        SwingUtilities.invokeLater(() -> {
            if (!saveErrorShown) {
                saveErrorShown = true;
                JOptionPane.showMessageDialog(this, message, "Save failed", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public void showStartupMessage(String message) {
        UiSupport.info(this, message);
    }

    private void close() {
        shutdown.run();
        dispose();
    }
}
