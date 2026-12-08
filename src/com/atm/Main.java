package com.atm;

import com.atm.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point of the ATM Simulator. */
public class Main {

    public static void main(String[] args) {
        try {
            // "Metal" looks the same on Windows, macOS and Linux and respects our custom colours
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }
        // Swing components must be created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
