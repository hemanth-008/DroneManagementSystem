package com.smartdrone.ui;

import java.awt.Font;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public class UiStyle {
    public static void setReadableFonts() {
        String[] keys = {"Label.font", "Button.font", "TextField.font", "ComboBox.font",
                "Table.font", "TableHeader.font", "TabbedPane.font", "Menu.font",
                "MenuItem.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "ProgressBar.font", "List.font"};
        for (String key : keys) {
            Font font = UIManager.getFont(key);
            if (font != null) { UIManager.put(key, new FontUIResource(font.deriveFont(15f))); }
        }
    }
}
