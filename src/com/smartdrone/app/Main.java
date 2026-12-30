package com.smartdrone.app;

import com.smartdrone.service.DeliveryService;
import com.smartdrone.storage.DataStore;
import com.smartdrone.storage.FileRepository;
import com.smartdrone.storage.StartupResult;
import com.smartdrone.storage.StoreLoader;
import com.smartdrone.ui.MainFrame;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        FileRepository<DataStore> repository = new FileRepository<DataStore>(Path.of("data", "state.bin"));
        StartupResult startup;
        try {
            startup = new StoreLoader().open(repository);
        } catch (IOException error) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Could not open the local data file: " + error.getMessage(),
                    "Startup failed", JOptionPane.ERROR_MESSAGE));
            return;
        }
        DeliveryService service = new DeliveryService(startup.store, repository, 6);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException error) {
                // The default Swing appearance remains available.
            }
            MainFrame frame = new MainFrame(service, () -> { });
            frame.setVisible(true);
            for (String message : startup.messages) { frame.showStartupMessage(message); }
        });
    }
}
