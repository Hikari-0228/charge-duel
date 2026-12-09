package chargeduel.client;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;

/** 等待畫面：等對手連線、等對手選角。 */
public class WaitingPanel extends JPanel {

    private final JLabel label = UiStyle.label("", UiStyle.LARGE, UiStyle.TEXT);

    public WaitingPanel() {
        setBackground(UiStyle.BACKGROUND);
        setLayout(new BorderLayout());
        label.setHorizontalAlignment(SwingConstants.CENTER);
        add(label, BorderLayout.CENTER);
    }

    void setMessage(String text) {
        label.setText(text);
    }
}
