package chargeduel.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

/** 畫面共用的顏色、字型和按鈕樣式，集中在這裡方便統一修改。 */
public final class UiStyle {

    public static final Color BACKGROUND = new Color(24, 26, 40);
    public static final Color PANEL = new Color(38, 42, 64);
    public static final Color BORDER = new Color(80, 88, 130);
    public static final Color TEXT = new Color(235, 235, 245);
    public static final Color TEXT_DIM = new Color(150, 155, 180);
    public static final Color ACCENT = new Color(255, 200, 60);
    public static final Color DAMAGE = new Color(255, 90, 90);
    public static final Color HEAL = new Color(110, 230, 120);

    /** 用 Dialog 邏輯字型，Windows / macOS 都會自動找到中文字型。 */
    public static Font font(int style, int size) {
        return new Font(Font.DIALOG, style, size);
    }

    public static final Font TITLE = font(Font.BOLD, 56);
    public static final Font LARGE = font(Font.BOLD, 28);
    public static final Font NORMAL = font(Font.PLAIN, 18);
    public static final Font NORMAL_BOLD = font(Font.BOLD, 18);
    public static final Font SMALL = font(Font.PLAIN, 14);

    private UiStyle() {
    }

    public static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(NORMAL_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return b;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }
}
