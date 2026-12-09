package chargeduel.client;

import chargeduel.client.art.SpriteAnimator;
import chargeduel.client.art.SpriteAnimator.Anim;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 戰鬥畫面中間的「舞台」：左邊是自己、右邊是對手，還有飄起來的傷害數字。
 * 用一個 javax.swing.Timer 每 100ms 讓兩個 SpriteAnimator 換下一格並重畫。
 */
public class ArenaPanel extends JPanel {

    private static final int TICK_MILLIS = 100;

    private SpriteAnimator left;
    private SpriteAnimator right;
    private final List<FloatingText> texts = new ArrayList<>();

    /** 角色頭上飄起來的文字（例如 -20、+22、最後防線！）。 */
    private static class FloatingText {
        final boolean leftSide;
        final String text;
        final Color color;
        final int offset;
        int age = 0;

        FloatingText(boolean leftSide, String text, Color color, int offset) {
            this.leftSide = leftSide;
            this.text = text;
            this.color = color;
            this.offset = offset;
        }
    }

    public ArenaPanel() {
        setOpaque(true);
        Timer timer = new Timer(TICK_MILLIS, e -> {
            if (left != null) left.tick();
            if (right != null) right.tick();
            Iterator<FloatingText> it = texts.iterator();
            while (it.hasNext()) {
                FloatingText t = it.next();
                t.age++;
                if (t.age > 15) {
                    it.remove();
                }
            }
            repaint();
        });
        timer.start();
    }

    public void setCharacters(String myId, String opponentId) {
        left = new SpriteAnimator(myId);
        right = new SpriteAnimator(opponentId);
        texts.clear();
    }

    public void playBoth(Anim anim) {
        play(true, anim);
        play(false, anim);
    }

    public void play(boolean leftSide, Anim anim) {
        SpriteAnimator s = leftSide ? left : right;
        if (s != null) {
            s.play(anim);
        }
    }

    public void addText(boolean leftSide, String text, Color color) {
        int offset = 0;
        for (FloatingText t : texts) {
            if (t.leftSide == leftSide) {
                offset++;
            }
        }
        texts.add(new FloatingText(leftSide, text, color, offset));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;
        int w = getWidth();
        int h = getHeight();
        int floorY = h - 40;

        // 背景與地板
        g.setPaint(new GradientPaint(0, 0, new Color(40, 44, 80), 0, floorY, new Color(90, 70, 110)));
        g.fillRect(0, 0, w, floorY);
        g.setColor(new Color(50, 40, 60));
        g.fillRect(0, floorY, w, h - floorY);
        g.setColor(new Color(120, 100, 140));
        g.fillRect(0, floorY, w, 3);

        int size = SpriteAnimator.DISPLAY_SIZE;
        int leftX = w / 4 - size / 2;
        int rightX = w * 3 / 4 - size / 2;
        int y = floorY - size + 8;
        if (left != null) left.draw(g, leftX, y, false);
        if (right != null) right.draw(g, rightX, y, true);

        // 飄字
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(UiStyle.LARGE);
        for (FloatingText t : texts) {
            int cx = (t.leftSide ? leftX : rightX) + size / 2;
            int ty = y - 10 - t.offset * 34 - t.age * 3;
            int tw = g.getFontMetrics().stringWidth(t.text);
            g.setColor(Color.BLACK);
            g.drawString(t.text, cx - tw / 2 + 2, ty + 2);
            g.setColor(t.color);
            g.drawString(t.text, cx - tw / 2, ty);
        }
    }
}
