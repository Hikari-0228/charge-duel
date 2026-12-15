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
    private String leftId;
    private String rightId;

    // 角色頭上的 EP 大字（null 代表不顯示），左邊每次增加都會彈一下
    private String leftEpText;
    private String rightEpText;
    private long leftEpBump = 0;

    // 蓄能變大：只有自己（左邊）會變大，對手看不到你的大小，你也看不到對手的
    /** 每幾點 EP 升一級（升級時會彈一下並飄字）。 */
    public static final int GROW_STEP = 10;
    /** EP 到這個值時長到最大（5 秒大約能點 40~50 下）。 */
    public static final int GROW_FULL_EP = 50;
    /** 最大時是原本的幾倍。 */
    public static final double GROW_MAX_SCALE = 1.7;
    private double growTarget = 1.0;
    private double growScale = 1.0;
    private int growLevel = 0;
    private long growPop = 0;

    // EP 比拼特寫（斜線切入），cutLeftWins：TRUE 左邊高、FALSE 右邊高、null 平手
    public static final int CUTIN_MILLIS = 1500;
    private long cutStart = -1;
    private Boolean cutLeftWins;
    private int cutLeftEp;
    private int cutRightEp;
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

    // 揭曉行動時的走位：[0] 左、[1] 右
    /** 衝過去 → 停在對手面前揮武器 → 跑回來，各段的時間點（毫秒）。 */
    public static final int DASH_ARRIVE = 250;
    private static final int DASH_LEAVE = 850;
    private static final int DASH_END = 1150;
    private final long[] moveStart = { -1, -1 };
    /** true：衝向對手攻擊；false：稍微往後退。 */
    private final boolean[] moveIsDash = new boolean[2];
    /** 雙方都攻擊時，兩邊各衝到中間對撞。 */
    private boolean bothDash = false;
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
            // 大小慢慢追上目標，看起來是「長大」而不是瞬間跳
            growScale += (growTarget - growScale) * 0.25;
            repaint();
        }).start();
    }

    // ===== 給 BattlePanel 呼叫的方法 =====

    public void setCharacters(String myId, String opponentId) {
        left = new SpriteAnimator(myId);
        right = new SpriteAnimator(opponentId);
        leftId = myId;
        rightId = opponentId;
        leftEpText = null;
        rightEpText = null;
        cutStart = -1;
        texts.clear();
        actionStart = -1;
        moveStart[0] = -1;
        moveStart[1] = -1;
        growTarget = 1.0;
        growScale = 1.0;
        growLevel = 0;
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

    /** 設定角色頭上的 EP 大字；傳 null 隱藏。 */
    public void setEpText(String leftText, String rightText) {
        if (leftText != null && !leftText.equals(leftEpText)) {
            leftEpBump = System.currentTimeMillis();
        }
        leftEpText = leftText;
        rightEpText = rightText;
    }

    /** 播放 EP 比拼特寫：EP 高的一方在畫面中間的斜帶裡放大登場。 */
    public void showEpCutIn(int leftEp, int rightEp) {
        cutLeftEp = leftEp;
        cutRightEp = rightEp;
        cutLeftWins = (leftEp == rightEp) ? null : Boolean.valueOf(leftEp > rightEp);
        cutStart = System.currentTimeMillis();
        // 兩邊都擺出蓄能的姿勢，特寫裡看起來比較有氣勢
        playBoth(Anim.CHARGE);
    }

    /**
     * 揭曉行動時的走位。攻擊的一方衝到對手面前，沒攻擊的一方稍微後退。
     * 只負責位置，動作動畫（ATTACK 等）由 BattlePanel 另外播放。
     */
    public void startMoves(boolean leftAttacks, boolean rightAttacks) {
        long now = System.currentTimeMillis();
        moveStart[0] = now;
        moveStart[1] = now;
        moveIsDash[0] = leftAttacks;
        moveIsDash[1] = rightAttacks;
        bothDash = leftAttacks && rightAttacks;
    }

    /**
     * 算出某一邊目前往「對手方向」移動了多少像素（負數代表往後退）。
     * 衝刺：0~250ms 加速衝過去，停到 850ms，再用 300ms 跑回來。
     * 後退：150ms 退後，同樣在 850ms 開始回到原位。
     */
    private int moveOffset(int side, long now, int gap) {
        if (moveStart[side] < 0) {
            return 0;
        }
        long t = now - moveStart[side];
        if (t >= DASH_END) {
            return 0;
        }
        double amount;
        int arrive = moveIsDash[side] ? DASH_ARRIVE : 150;
        if (t < arrive) {
            double p = t / (double) arrive;
            amount = 1 - (1 - p) * (1 - p);          // 先快後慢
        } else if (t < DASH_LEAVE) {
            amount = 1;
        } else {
            double p = (t - DASH_LEAVE) / (double) (DASH_END - DASH_LEAVE);
            amount = 1 - p * p;
        }
        if (moveIsDash[side]) {
            int distance = bothDash ? gap / 2 : gap;  // 雙方都攻擊就在中間撞上
            return (int) (amount * distance);
        }
        return (int) (-amount * 36);
    }

    /**
     * 依自己的 EP 設定角色大小：EP 0 是原本大小，EP 50 是 1.7 倍，中間平滑變大。
     * 每過 10 點會彈一下並飄出「力量 UP！」。
     */
    public void setLeftGrowth(int ep) {
        double ratio = Math.min(ep, GROW_FULL_EP) / (double) GROW_FULL_EP;
        growTarget = 1 + (GROW_MAX_SCALE - 1) * ratio;
        int level = Math.min(ep, GROW_FULL_EP) / GROW_STEP;
        if (level > growLevel) {
            growPop = System.currentTimeMillis();
            addText(true, "力量 UP！", UiStyle.ACCENT);
        }
        growLevel = level;
    }

    /** 回到原本大小（結算揭曉、新回合開始時）。 */
    public void resetGrowth() {
        growTarget = 1.0;
        growLevel = 0;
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
        // 走位：衝到距離對手大約半個角色寬的地方
        int gap = rightX - leftX - (int) (size * 0.6);
        int leftMove = moveOffset(0, now, gap);
        int rightMove = moveOffset(1, now, gap);
        // 自己的角色以腳底中心為基準放大（升級瞬間多彈一下）
        double pop = Math.max(0, 1 - (now - growPop) / 220.0) * 0.12;
        double leftScale = growScale + pop;
        int leftTop = y + size - (int) (size * leftScale);
        if (left != null) {
            Graphics2D lg = (Graphics2D) g.create();
            lg.translate(leftX - slide + leftMove + size / 2.0, y + size);
            lg.scale(leftScale, leftScale);
            left.draw(lg, -size / 2, -size, false);
            lg.dispose();
        }
        if (right != null) right.draw(g, rightX + slide - rightMove, y, true);

        // 角色頭上的 EP 大字
        Font epFont = UiStyle.font(Font.BOLD, 46);
        double bump = Math.max(0, 1 - (now - leftEpBump) / 150.0);
        drawOutlined(g, leftEpText, epFont, UiStyle.ACCENT, leftX - slide + size / 2, leftTop - 40, 1 + 0.25 * bump, 1.0);
        drawOutlined(g, rightEpText, epFont, UiStyle.TEXT_DIM, rightX + slide + size / 2, y - 40, 1.0, 1.0);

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

        // EP 比拼特寫畫在最上層（不跟著震動）
        if (cutStart > 0 && now - cutStart < CUTIN_MILLIS) {
            Graphics2D cg = (Graphics2D) graphics.create();
            cg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawCutIn(cg, now - cutStart, w, h);
            cg.dispose();
        }
    }

    /**
     * EP 比拼特寫：
     *   1. 背景變暗
     *   2. 一條斜斜的色帶從 EP 高的那一側滑進畫面中間（最後再滑出去）
     *   3. 色帶裡有速度線，EP 高的角色放大特寫；另一邊寫 EP 數字
     * 平手時兩個角色各佔色帶一端。
     */
    private void drawCutIn(Graphics2D g, long t, int w, int h) {
        int in = 220;
        int out = 250;
        // 淡入淡出
        double fade = t < in ? t / (double) in : t > CUTIN_MILLIS - out ? (CUTIN_MILLIS - t) / (double) out : 1;
        g.setColor(new Color(0, 0, 0, (int) (150 * fade)));
        g.fillRect(0, 0, w, h);

        boolean tie = cutLeftWins == null;
        boolean leftWins = !tie && cutLeftWins;
        int dir = leftWins || tie ? -1 : 1;   // 從哪一側滑進來
        double slideIn = t < in ? 1 - Math.pow(t / (double) in, 3) : 0;
        double slideOut = t > CUTIN_MILLIS - out ? Math.pow((t - (CUTIN_MILLIS - out)) / (double) out, 2) : 0;
        int ox = (int) (dir * slideIn * w - dir * slideOut * w);

        // 斜帶的四個角：左低右高
        int cy = h / 2;
        int bh = (int) (h * 0.24);
        int s = (int) (h * 0.12);
        int[] xs = { ox - 50, ox + w + 50, ox + w + 50, ox - 50 };
        int[] ys = { cy - bh + s, cy - bh - s, cy + bh - s, cy + bh + s };
        java.awt.Polygon band = new java.awt.Polygon(xs, ys, 4);

        String winnerId = tie ? leftId : leftWins ? leftId : rightId;
        Color c = chargeduel.client.art.CharacterLook.mainColor(winnerId);
        Graphics2D bg = (Graphics2D) g.create();
        bg.clip(band);
        bg.setPaint(new GradientPaint(0, cy - bh, c.darker().darker(), 0, cy + bh, c.darker()));
        bg.fill(band);

        // 速度線：沿著斜帶方向、會往前跑的白色細線
        bg.setStroke(new BasicStroke(3));
        double slope = -2.0 * s / (w + 100);
        for (int i = 0; i < 18; i++) {
            int lineY = cy - bh + (i * 37) % (2 * bh + 2 * s) - s;
            int speed = 2 + i % 3;
            int len = 120 + (i * 53) % 160;
            int x0 = (int) (((t * speed + i * 211) % (w + 400)) - 200);
            if (!leftWins && !tie) {
                x0 = w - x0;   // 右邊贏時速度線往左跑
            }
            bg.setColor(new Color(255, 255, 255, 40 + (i * 23) % 60));
            bg.drawLine(x0, lineY + (int) (slope * x0), x0 + len, lineY + (int) (slope * (x0 + len)));
        }

        // 角色特寫：小生物在 48×48 格子裡偏下方（大約 y=30 附近），
        // 所以放大後把格子往上移，讓身體落在斜帶中間，頭頂和腳被斜帶切掉，像特寫鏡頭
        int closeSize = (int) (bh * 4.2);
        int closeY = cy - (int) (closeSize * 0.66);
        if (tie) {
            drawCloseUp(bg, left, w / 4 - closeSize / 2 + ox, closeY, closeSize, false);
            drawCloseUp(bg, right, w * 3 / 4 - closeSize / 2 + ox, closeY, closeSize, true);
        } else if (leftWins) {
            drawCloseUp(bg, left, (int) (w * 0.02) + ox, closeY, closeSize, false);
        } else {
            drawCloseUp(bg, right, (int) (w * 0.98) - closeSize + ox, closeY, closeSize, true);
        }
        bg.dispose();

        // 斜帶上下的白色斜線
        g.setStroke(new BasicStroke(6));
        g.setColor(new Color(255, 255, 255, (int) (230 * fade)));
        g.drawLine(xs[0], ys[0], xs[1], ys[1]);
        g.drawLine(xs[3], ys[3], xs[2], ys[2]);
        g.setStroke(new BasicStroke(2));
        g.drawLine(xs[0], ys[0] - 14, xs[1], ys[1] - 14);
        g.drawLine(xs[3], ys[3] + 14, xs[2], ys[2] + 14);

        // 文字：放在角色的另一邊
        int textX = tie ? w / 2 + ox : leftWins ? (int) (w * 0.66) + ox : (int) (w * 0.34) + ox;
        double pop = t < in + 150 ? 1.6 - 0.6 * Math.min(1, Math.max(0, (t - in) / 150.0)) : 1.0;
        String title = tie ? "EP 平手！" : "EP " + Math.max(cutLeftEp, cutRightEp);
        String sub = tie ? "勢均力敵" : leftWins ? "蓄能勝出！" : "對手蓄能勝出！";
        drawOutlined(g, title, UiStyle.font(Font.BOLD | Font.ITALIC, 84), UiStyle.ACCENT, textX, cy + 10, pop, fade);
        drawOutlined(g, sub, UiStyle.font(Font.BOLD, 34), Color.WHITE, textX, cy + 56, 1.0, fade);
        drawOutlined(g, "你 " + cutLeftEp + "  :  " + cutRightEp + " 對手", UiStyle.font(Font.BOLD, 26),
                new Color(230, 230, 240), textX, cy - 80, 1.0, fade);
    }

    private static void drawCloseUp(Graphics2D g, SpriteAnimator sprite, int x, int y, int size, boolean mirror) {
        if (sprite == null) {
            return;
        }
        Graphics2D sg = (Graphics2D) g.create();
        sg.translate(x, y);
        double scale = size / (double) SpriteAnimator.DISPLAY_SIZE;
        sg.scale(scale, scale);
        sprite.draw(sg, 0, 0, mirror);
        sg.dispose();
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
