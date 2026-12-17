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
            setText(format(remaining));
            if (remaining == 0) {
                ((Timer) e.getSource()).stop();
            }
        });
    }

    public void start(int seconds) {
        remaining = seconds;
        setText(format(seconds));
        timer.restart();
    }

    /** 60 秒以上顯示成「分:秒」（例如 4:59），以下只顯示秒數。 */
    static String format(int seconds) {
        if (seconds < 60) {
            return String.valueOf(seconds);
        }
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public void stop() {
        timer.stop();
        setText(" ");
    }
}
