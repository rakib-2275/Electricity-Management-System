
package electricitytracker;

import javax.swing.SwingUtilities;
import gui.AppliancePanel;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new AppliancePanel();
        });
    }
}
