package chargeduel.client;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** HP 條：名字 + 長條 + 數字。mirror 為 true 時從右往左填（右邊玩家用）。 */
public class HpBar extends JComponent {

    private final boolean mirror;
    private String title = "";
    private int hp = 100;
    private int maxHp = 100;

    public HpBar(boolean mirror) {
        this.mirror = mirror;
        setPreferredSize(new Dimension(200, 82));
    }

    public void setTitle(String title) {
        this.title = title;
        repaint();
    }

    public void setHp(int hp, int maxHp) {
        this.hp = Math.max(0, hp);
        this.maxHp = maxHp;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int barY = 34;
        int barH = 40;

        g.setFont(UiStyle.font(Font.BOLD, 22));
        g.setColor(UiStyle.TEXT);
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, mirror ? w - titleWidth : 0, 24);

        g.setColor(new Color(60, 20, 30));
        g.fillRect(0, barY, w, barH);
        double ratio = (double) hp / maxHp;
        int fill = (int) (w * ratio);
        g.setColor(ratio > 0.5 ? new Color(90, 210, 100) : ratio > 0.25 ? new Color(240, 200, 60) : UiStyle.DAMAGE);
        g.fillRect(mirror ? w - fill : 0, barY, fill, barH);
        // 上半部加一條亮色，看起來比較有立體感
        g.setColor(new Color(255, 255, 255, 50));
        g.fillRect(mirror ? w - fill : 0, barY + 3, fill, barH / 3);
        g.setColor(UiStyle.BORDER);
        g.drawRect(0, barY, w - 1, barH);
        g.drawRect(1, barY + 1, w - 3, barH - 2);

        String text = hp + " / " + maxHp;
        g.setFont(UiStyle.font(Font.BOLD, 24));
        g.setColor(Color.WHITE);
        int tw = g.getFontMetrics().stringWidth(text);
        int ty = barY + barH / 2 + g.getFontMetrics().getAscent() / 2 - 3;
        g.setColor(new Color(0, 0, 0, 160));
        g.drawString(text, (mirror ? 10 : w - tw - 10) + 2, ty + 2);
        g.setColor(Color.WHITE);
        g.drawString(text, mirror ? 10 : w - tw - 10, ty);
    }
}
