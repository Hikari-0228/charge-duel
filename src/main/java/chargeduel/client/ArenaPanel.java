package chargeduel.client;

import chargeduel.client.art.SpriteAnimator;
import chargeduel.client.art.SpriteAnimator.Anim;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 戰鬥畫面中間的「舞台」：左邊是自己、右邊是對手。
 *
 * 除了兩個角色的動畫，還負責各種特效：
 *   入場（兩邊滑進來 + VS）、正中央大字倒數、揭曉行動時頭上的大字、
 *   傷害數字飄字、受擊震動與閃光。
 *
 * 一個 javax.swing.Timer 每 30ms 重畫一次讓特效順暢；角色動畫則每 100ms 才換一格。
 * 特效都用「開始時間」計算目前進度，所以不用另外記每一格的狀態。
 */
public class ArenaPanel extends JPanel {

    private static final int REPAINT_MILLIS = 30;
    private static final int SPRITE_FRAME_MILLIS = 100;
    private static final int ENTRANCE_MILLIS = 900;
    private static final int VS_START = 700;
    private static final int VS_END = 2300;
    private static final int ACTION_LABEL_MILLIS = 1800;
    private static final int FLOAT_MILLIS = 1500;
    private static final int SHAKE_MILLIS = 350;

    private SpriteAnimator left;
    private SpriteAnimator right;
    private long lastSpriteTick = 0;

    private long entranceStart = -1;

    // 正中央的大字（倒數數字）和下面一行小字
    private String centerText = "";
    private String centerSubtitle = "";
    private Color centerColor = UiStyle.ACCENT;
    private long centerStart = 0;

    // 揭曉行動時頭上的大字，[0] 左、[1] 右
    private final String[] actionText = new String[2];
    private final Color[] actionColor = new Color[2];
    private long actionStart = -1;

    private long shakeStart = -1;
    private final Random random = new Random();
    private final List<FloatingText> texts = new ArrayList<>();

    /** 角色頭上飄起來的文字（例如 -20、+22、最後防線！）。 */
    private static class FloatingText {
        final boolean leftSide;
        final String text;
        final Color color;
        final int offset;
        final long start = System.currentTimeMillis();

        FloatingText(boolean leftSide, String text, Color color, int offset) {
            this.leftSide = leftSide;
            this.text = text;
            this.color = color;
            this.offset = offset;
        }
    }

    public ArenaPanel() {
        setOpaque(true);
        new Timer(REPAINT_MILLIS, e -> {
            long now = System.currentTimeMillis();
            if (now - lastSpriteTick >= SPRITE_FRAME_MILLIS) {
                lastSpriteTick = now;
                if (left != null) left.tick();
                if (right != null) right.tick();
            }
            texts.removeIf(t -> now - t.start > FLOAT_MILLIS);
            repaint();
        }).start();
    }

    // ===== 給 BattlePanel 呼叫的方法 =====

    public void setCharacters(String myId, String opponentId) {
        left = new SpriteAnimator(myId);
        right = new SpriteAnimator(opponentId);
        texts.clear();
        actionStart = -1;
        clearCenter();
    }

    /** 播放入場動畫：兩邊角色從畫面外滑進來，接著出現 VS。 */
    public void startEntrance() {
        entranceStart = System.currentTimeMillis();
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

    /** 正中央顯示大字（例如倒數 3、2、1），每次換字都會有放大彈出的效果。 */
    public void setCenter(String text, String subtitle, Color color) {
        centerText = text;
        centerSubtitle = subtitle;
        centerColor = color;
        centerStart = System.currentTimeMillis();
    }

    public void clearCenter() {
        centerText = "";
        centerSubtitle = "";
    }

    /** 揭曉行動：雙方頭上同時跳出大字。 */
    public void showActions(String leftText, Color leftColor, String rightText, Color rightColor) {
        actionText[0] = leftText;
        actionColor[0] = leftColor;
        actionText[1] = rightText;
        actionColor[1] = rightColor;
        actionStart = System.currentTimeMillis();
    }

    /** 受擊震動。 */
    public void shake() {
        shakeStart = System.currentTimeMillis();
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

    // ===== 畫圖 =====

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        long now = System.currentTimeMillis();
        int w = getWidth();
        int h = getHeight();
        int floorY = h - 40;

        // 背景與地板（不跟著震動）
        g.setPaint(new GradientPaint(0, 0, new Color(40, 44, 80), 0, floorY, new Color(90, 70, 110)));
        g.fillRect(0, 0, w, floorY);
        g.setColor(new Color(50, 40, 60));
        g.fillRect(0, floorY, w, h - floorY);
        g.setColor(new Color(120, 100, 140));
        g.fillRect(0, floorY, w, 3);

        // 震動：在一小段時間內隨機位移，越來越小
        if (shakeStart > 0 && now - shakeStart < SHAKE_MILLIS) {
            double power = 1 - (now - shakeStart) / (double) SHAKE_MILLIS;
            g.translate((random.nextDouble() * 2 - 1) * 10 * power, (random.nextDouble() * 2 - 1) * 6 * power);
        }

        int size = SpriteAnimator.DISPLAY_SIZE;
        int leftX = w / 4 - size / 2;
        int rightX = w * 3 / 4 - size / 2;
        int y = floorY - size + 8;

        // 入場：從畫面外滑進來（先快後慢）
        int slide = 0;
        if (entranceStart > 0) {
            double p = Math.min(1, (now - entranceStart) / (double) ENTRANCE_MILLIS);
            double eased = 1 - Math.pow(1 - p, 3);
            slide = (int) ((1 - eased) * (w / 2.0));
        }
        if (left != null) left.draw(g, leftX - slide, y, false);
        if (right != null) right.draw(g, rightX + slide, y, true);

        // 傷害 / 治療飄字
        Font floatFont = UiStyle.font(Font.BOLD, 34);
        for (FloatingText t : texts) {
            double age = (now - t.start) / (double) FLOAT_MILLIS;
            int cx = (t.leftSide ? leftX : rightX) + size / 2;
            int ty = y - 20 - t.offset * 40 - (int) (age * 50);
            drawOutlined(g, t.text, floatFont, t.color, cx, ty, 1.0, 1 - age * 0.6);
        }

        // 揭曉行動的大字：彈出放大 → 停留 → 淡出
        if (actionStart > 0 && now - actionStart < ACTION_LABEL_MILLIS) {
            double age = now - actionStart;
            double scale = age < 200 ? 2.2 - 1.2 * (age / 200) : 1.0;
            double alpha = age > ACTION_LABEL_MILLIS - 400 ? (ACTION_LABEL_MILLIS - age) / 400 : 1.0;
            Font f = UiStyle.font(Font.BOLD, 54);
            drawOutlined(g, actionText[0], f, actionColor[0], leftX + size / 2, y - 120, scale, alpha);
            drawOutlined(g, actionText[1], f, actionColor[1], rightX + size / 2, y - 120, scale, alpha);
        }

        // VS
        if (entranceStart > 0 && now - entranceStart > VS_START && now - entranceStart < VS_END) {
            double age = now - entranceStart - VS_START;
            double scale = age < 250 ? 3 - 2 * (age / 250) : 1.0;
            double alpha = age > (VS_END - VS_START - 300) ? (VS_END - VS_START - age) / 300 : 1.0;
            drawOutlined(g, "VS", UiStyle.font(Font.BOLD | Font.ITALIC, 120), UiStyle.ACCENT,
                    w / 2, h / 2 + 30, scale, alpha);
        }

        // 正中央大字倒數
        if (!centerText.isEmpty()) {
            double age = now - centerStart;
            double scale = age < 180 ? 1.8 - 0.8 * (age / 180) : 1.0;
            drawOutlined(g, centerText, UiStyle.font(Font.BOLD, 150), centerColor, w / 2, h / 2 + 20, scale, 1.0);
            if (!centerSubtitle.isEmpty()) {
                drawOutlined(g, centerSubtitle, UiStyle.font(Font.BOLD, 34), Color.WHITE, w / 2, h / 2 + 75, 1.0, 1.0);
            }
        }
        g.dispose();
    }

    /**
     * 畫「黑框 + 彩色」的醒目文字，以 (cx, baseline) 為中心縮放。
     * @param alpha 0~1 透明度
     */
    private static void drawOutlined(Graphics2D g, String text, Font font, Color color,
                                     int cx, int baseline, double scale, double alpha) {
        if (text == null || text.isEmpty() || alpha <= 0) {
            return;
        }
        GlyphVector gv = font.createGlyphVector(g.getFontRenderContext(), text);
        double tw = gv.getVisualBounds().getWidth();
        AffineTransform at = new AffineTransform();
        at.translate(cx, baseline);
        at.scale(scale, scale);
        at.translate(-tw / 2, 0);
        Shape shape = at.createTransformedShape(gv.getOutline());

        int a = (int) (255 * Math.max(0, Math.min(1, alpha)));
        g.setStroke(new BasicStroke((float) (font.getSize() / 9.0 * scale),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(20, 15, 30, a));
        g.draw(shape);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
        g.fill(shape);
    }
}
