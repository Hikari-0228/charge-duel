package chargeduel.client;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * 倒數顯示。只是「顯示用」：真正的時間由伺服器控制（伺服器權威）。
 */
public class CountdownLabel extends JLabel {

    private int remaining;
    private final Timer timer;

    public CountdownLabel() {
        setFont(UiStyle.LARGE);
        setForeground(UiStyle.ACCENT);
        setHorizontalAlignment(SwingConstants.CENTER);
        timer = new Timer(1000, e -> {
            remaining = Math.max(0, remaining - 1);
            setText(String.valueOf(remaining));
            if (remaining == 0) {
                ((Timer) e.getSource()).stop();
            }
        });
    }

    public void start(int seconds) {
        remaining = seconds;
        setText(String.valueOf(seconds));
        timer.restart();
    }

    public void stop() {
        timer.stop();
        setText(" ");
    }
}
