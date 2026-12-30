package com.smartdrone.ui;

import com.smartdrone.service.Snapshot;
import javax.swing.JPanel;

class LiveMapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private transient Snapshot snapshot = new Snapshot();

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        repaint();
    }
}
