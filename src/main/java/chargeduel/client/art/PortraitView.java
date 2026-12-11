package chargeduel.client.art;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * 顯示角色立繪，並播放待機動畫。
 *
 * 立繪檔是一張橫排的動畫圖：每格 128×256，格數 = 圖片寬度 ÷ 128
 * （例如 512×256 就是 4 格）。只有一格（128×256）時就當成靜態圖。
 * 依元件大小等比放大，用最近鄰縮放保持像素感。沒有立繪檔就顯示色塊佔位圖。
 */
public class PortraitView extends JComponent {

    /** 每一格立繪的大小。 */
    public static final int FRAME_W = 128;
    public static final int FRAME_H = 256;
    /** 每格停留的毫秒數。 */
    private static final int FRAME_MS = 180;

    private BufferedImage image;
    private int frameCount = 1;
    private int frame = 0;
    private final Timer timer;

    /** 點選時的「彈跳」效果：開始時間與長度。 */
    private static final int POP_MS = 350;
    private long popStart = -1;
    private final Timer popTimer;

    // ===== 對話框 =====
    private static final int CHAR_MS = 45;          // 打字速度：每個字幾毫秒
    private static final int SPEECH_STAY_MS = 2500; // 打完字後停留多久
    private String speech;
    private Color speechColor = Color.WHITE;
    private long speechStart = -1;
    private final Timer speechTimer;

    public PortraitView() {
        setPreferredSize(new Dimension(256, 512));
        // Swing Timer 在畫面執行緒上觸發，可以直接 repaint
        timer = new Timer(FRAME_MS, e -> {
            frame = (frame + 1) % frameCount;
            repaint();
        });
        // 彈跳效果需要比較順，用 30ms 重畫，效果結束就停
        popTimer = new Timer(30, e -> {
            repaint();
            if (System.currentTimeMillis() - popStart > POP_MS) {
                ((Timer) e.getSource()).stop();
                popStart = -1;
            }
        });
        speechTimer = new Timer(40, e -> {
            repaint();
            if (speech == null) {
                ((Timer) e.getSource()).stop();
            }
        });
    }

    /** 角色頭上跳出對話框，一個字一個字打出來。 */
    public void say(String text, Color color) {
        speech = text;
        speechColor = color;
        speechStart = System.currentTimeMillis();
        speechTimer.restart();
    }

    /** 播放一次「彈跳 + 閃光」，選角時點角色用。 */
    public void pop() {
        popStart = System.currentTimeMillis();
        popTimer.restart();
    }

    /** 換角色；傳 null 代表不顯示。 */
    public void setCharacter(String characterId) {
        if (characterId == null) {
            image = null;
        } else {
            BufferedImage art = ArtLoader.portrait(characterId);
            image = (art != null) ? art : PlaceholderArt.portrait(characterId);
        }
        frame = 0;
        frameCount = countFrames(image);
        if (frameCount > 1) {
            timer.restart();
        } else {
            timer.stop();
        }
        repaint();
    }

    /** 寬度是 128 的整數倍、高度是 256，才當作多格動畫。 */
    private static int countFrames(BufferedImage img) {
        if (img == null || img.getHeight() != FRAME_H || img.getWidth() % FRAME_W != 0) {
            return 1;
        }
        return Math.max(1, img.getWidth() / FRAME_W);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (image == null) {
            return;
        }
        // 取出目前這一格
        int srcW = image.getWidth() / frameCount;
        int srcH = image.getHeight();
        int srcX = frame * srcW;

        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double scale = Math.min((double) getWidth() / srcW, (double) getHeight() / srcH);

        // 彈跳：先放大到 1.12 倍再縮回來；同時白色閃光淡出
        double t = (popStart < 0) ? 1 : Math.min(1.0, (System.currentTimeMillis() - popStart) / (double) POP_MS);
        double bounce = 1 + 0.12 * Math.sin(Math.PI * t);
        scale *= bounce * 0.92;  // 0.92：留一點空間給放大

        int w = (int) (srcW * scale);
        int h = (int) (srcH * scale);
        int x = (getWidth() - w) / 2;
        int y = getHeight() - h;  // 腳底對齊下緣
        g.drawImage(image, x, y, x + w, y + h, srcX, 0, srcX + srcW, srcH, null);

        if (t < 1) {
            // 閃光：只在角色本身的像素上疊白色
            BufferedImage flash = new BufferedImage(srcW, srcH,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D fg = flash.createGraphics();
            fg.drawImage(image, 0, 0, srcW, srcH, srcX, 0, srcX + srcW, srcH, null);
            fg.setComposite(AlphaComposite.SrcAtop);
            fg.setColor(new Color(255, 255, 255, (int) (180 * (1 - t))));
            fg.fillRect(0, 0, srcW, srcH);
            fg.dispose();
            g.drawImage(flash, x, y, w, h, null);
        }
        drawSpeech(g);
    }

    /** 畫對話框：圓角白框 + 下方小尖角，文字依時間逐字出現。 */
    private void drawSpeech(Graphics2D g) {
        if (speech == null) {
            return;
        }
        long age = System.currentTimeMillis() - speechStart;
        int shown = (int) Math.min(speech.length(), age / CHAR_MS);
        long doneAt = (long) speech.length() * CHAR_MS;
        if (age > doneAt + SPEECH_STAY_MS) {
            speech = null;
            return;
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        java.awt.Font font = new java.awt.Font(java.awt.Font.DIALOG, java.awt.Font.BOLD, 20);
        g.setFont(font);
        java.awt.FontMetrics fm = g.getFontMetrics();

        // 依元件寬度把整句切成幾行（先用整句算框的大小，打字時框不會一直變）
        int maxW = getWidth() - 40;
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (char ch : speech.toCharArray()) {
            if (fm.stringWidth(cur.toString() + ch) > maxW) {
                lines.add(cur.toString());
                cur.setLength(0);
            }
            cur.append(ch);
        }
        lines.add(cur.toString());

        int lineH = fm.getHeight();
        int boxW = 0;
        for (String l : lines) {
            boxW = Math.max(boxW, fm.stringWidth(l));
        }
        boxW += 28;
        int boxH = lineH * lines.size() + 18;
        int bx = (getWidth() - boxW) / 2;
        int by = 6;

        g.setColor(new Color(255, 255, 255, 235));
        g.fillRoundRect(bx, by, boxW, boxH, 18, 18);
        g.fillPolygon(new int[] { getWidth() / 2 - 10, getWidth() / 2 + 10, getWidth() / 2 },
                new int[] { by + boxH - 1, by + boxH - 1, by + boxH + 14 }, 3);
        g.setColor(speechColor);
        g.setStroke(new java.awt.BasicStroke(3));
        g.drawRoundRect(bx, by, boxW, boxH, 18, 18);

        g.setColor(new Color(30, 25, 40));
        int remaining = shown;
        int ty = by + 9 + fm.getAscent();
        for (String l : lines) {
            String part = l.substring(0, Math.min(l.length(), Math.max(0, remaining)));
            g.drawString(part, bx + 14, ty);
            remaining -= l.length();
            ty += lineH;
        }
    }

    /** 元件從畫面移除時停掉計時器，避免背景一直跑。 */
    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    /** 元件重新顯示時，若是動畫就繼續播。 */
    @Override
    public void addNotify() {
        super.addNotify();
        if (frameCount > 1) {
            timer.start();
        }
    }
}
