package chargeduel.client;

import javax.swing.SwingUtilities;

/** Client 進入點：開啟遊戲視窗。 */
public class ClientMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
