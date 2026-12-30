package com.smartdrone.app;

import com.smartdrone.service.DeliveryService;
import com.smartdrone.service.Simulation;
import com.smartdrone.service.SimulationConfig;
import com.smartdrone.storage.DataStore;
import com.smartdrone.storage.FileRepository;
import com.smartdrone.storage.StartupResult;
import com.smartdrone.storage.StoreLoader;
import com.smartdrone.ui.MainFrame;
import com.smartdrone.ui.UiStyle;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        SimulationConfig config;
        try {
            int tick = args.length > 0 ? Integer.parseInt(args[0]) : 500;
            int ticksPerKm = args.length > 1 ? Integer.parseInt(args[1]) : 6;
            double charge = args.length > 2 ? Double.parseDouble(args[2]) : 2.5;
            config = new SimulationConfig(tick, ticksPerKm, charge);
        } catch (IllegalArgumentException error) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Use 1–60000 ms, 1–1000 ticks per km and a charge rate above 0 up to 100.",
                    "Invalid timing", JOptionPane.ERROR_MESSAGE));
            return;
        }
        String dataDirectory = System.getProperty("smartdrone.dataDir", "data");
        FileRepository<DataStore> repository = new FileRepository<DataStore>(Path.of(dataDirectory, "state.bin"));
        StartupResult startup;
        try {
            startup = new StoreLoader().open(repository);
        } catch (IOException error) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Could not open the local data file: " + error.getMessage(),
                    "Startup failed", JOptionPane.ERROR_MESSAGE));
            return;
        }
        DeliveryService service = new DeliveryService(startup.store, repository, config.getTicksPerKm());
        Simulation simulation = new Simulation(startup.store, service, config);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException error) {
                // The default Swing appearance remains available.
            }
            UiStyle.setReadableFonts();
            MainFrame frame = new MainFrame(service, () -> simulation.stop());
            frame.setVisible(true);
            simulation.start();
            for (String message : startup.messages) { frame.showStartupMessage(message); }
        });
    }
}
