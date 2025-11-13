package schedulerapp;

import javax.swing.*;

public class SchedulerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                SchedulerGUI gui = new SchedulerGUI();
                gui.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to launch the application.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
