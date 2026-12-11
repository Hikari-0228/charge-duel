package chargeduel.client.art;

import chargeduel.battle.CharacterFactory;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * 還沒有正式美術素材時，用程式畫出的「色塊佔位圖」。
 * 尺寸和正式素材一樣（sprite 48×48、立繪 128×256），之後放進 PNG 就會自動取代。
 *
 * 畫法：在小圖上用 fillRect 一塊塊畫，放大時不平滑，就是像素風。
 */
public final class PlaceholderArt {

    private static final Color SKIN = new Color(255, 222, 196);
    private static final Color EYE = new Color(40, 30, 50);
    private static final Color SHOE = new Color(60, 45, 40);

    private PlaceholderArt() {
    }

    // ===================== 戰鬥 sprite（48×48，面向右）=====================

    public static BufferedImage spriteFrame(String id, SpriteAnimator.Anim anim, int frame) {
        BufferedImage img = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        CharacterLook look = CharacterLook.of(id);

        int dx = 0;
        int dy = 0;
        boolean weaponForward = false;
        switch (anim) {
            case IDLE:
                dy = (frame == 1 || frame == 2) ? 1 : 0;
                break;
            case CHARGE:
                dy = frame % 2;
                drawAura(g, frame);
                break;
            case ATTACK:
                dx = new int[] { 0, -2, 4, 8, 6, 2 }[frame];
                weaponForward = frame >= 2 && frame <= 4;
                break;
            case DEFEND:
                dy = 1;
                weaponForward = true;
                break;
            case HEAL:
                dy = (frame % 3 == 1) ? -1 : 0;
                break;
            case HURT:
                dx = new int[] { -4, -2, -1 }[frame];
                break;
            case DEAD:
                break;
        }

        if (anim == SpriteAnimator.Anim.DEAD) {
            // 往後倒下：每格多轉一點，最後一格躺平
            double angle = -Math.toRadians(new int[] { 15, 40, 70, 90 }[frame]);
            g.rotate(angle, 24, 44);
            drawChibi(g, id, look, 0, 0, false);
        } else {
            drawChibi(g, id, look, dx, dy, weaponForward);
        }

        if (anim == SpriteAnimator.Anim.HEAL) {
            drawSparkles(g, frame);
        }
        if (anim == SpriteAnimator.Anim.HURT && frame < 2) {
            // 受傷閃紅：只染有顏色的像素
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP, 0.5f));
            g.setColor(Color.RED);
            g.fillRect(0, 0, 48, 48);
        }
        g.dispose();
        return img;
    }

    private static void drawChibi(Graphics2D g, String id, CharacterLook look, int dx, int dy,
                                  boolean weaponForward) {
        int x = 12 + dx;
        int y = dy;

        // 長頭髮（雪丸，舊版人形佔位圖）畫在身體後面
        if (CharacterFactory.YUKIRIN.equals(id)) {
            g.setColor(look.hairDark);
            g.fillRect(x + 3, y + 12, 16, 22);
        }
        // 雙馬尾（炎丸，舊版人形佔位圖）
        if (CharacterFactory.HIZUKI.equals(id)) {
            g.setColor(look.hair);
            g.fillRect(x, y + 12, 3, 14);
            g.fillRect(x + 21, y + 12, 3, 14);
        }

        // 腳
        g.setColor(SHOE);
        g.fillRect(x + 7, y + 40, 4, 4);
        g.fillRect(x + 13, y + 40, 4, 4);
        // 身體（衣服）
        g.setColor(look.outfit);
        g.fillRect(x + 6, y + 26, 12, 14);
        g.setColor(look.outfitDark);
        g.fillRect(x + 6, y + 37, 12, 3);
        // 頭
        g.setColor(SKIN);
        g.fillRect(x + 4, y + 10, 16, 16);
        // 瀏海
        g.setColor(look.hair);
        g.fillRect(x + 3, y + 7, 18, 6);
        g.fillRect(x + 3, y + 13, 3, 6);
        // 眼睛（面向右）
        g.setColor(EYE);
        g.fillRect(x + 13, y + 17, 2, 3);
        g.fillRect(x + 17, y + 17, 2, 3);

        // 花冠（芽丸，舊版人形佔位圖）
        if (CharacterFactory.WAKABA.equals(id)) {
            g.setColor(new Color(255, 150, 190));
            g.fillRect(x + 5, y + 5, 2, 2);
            g.fillRect(x + 11, y + 4, 2, 2);
            g.fillRect(x + 17, y + 5, 2, 2);
        }

        drawWeapon(g, id, look, x, y, weaponForward);
    }

    private static void drawWeapon(Graphics2D g, String id, CharacterLook look, int x, int y,
                                   boolean forward) {
        if (CharacterFactory.HIZUKI.equals(id)) {
            // 大劍
            if (forward) {
                g.setColor(look.weapon);
                g.fillRect(x + 20, y + 27, 16, 3);
                g.setColor(look.hair);
                g.fillRect(x + 17, y + 26, 3, 5);
            } else {
                g.setColor(look.weapon);
                g.fillRect(x + 21, y + 6, 3, 28);
                g.setColor(look.hair);
                g.fillRect(x + 19, y + 33, 7, 2);
                g.fillRect(x + 21, y + 35, 3, 5);
            }
        } else if (CharacterFactory.YUKIRIN.equals(id)) {
            // 塔盾
            int sx = forward ? x + 20 : x + 16;
            g.setColor(look.weapon);
            g.fillRect(sx, y + 18, 8, 24);
            g.setColor(look.weaponDark);
            g.fillRect(sx, y + 18, 8, 2);
            g.fillRect(sx + 3, y + 22, 2, 16);
        } else {
            // 葉杖
            g.setColor(look.weapon);
            g.fillRect(x + 21, y + 10, 2, 34);
            g.setColor(look.hair);
            g.fillRect(x + 19, y + 7, 6, 4);
        }
    }

    /** 蓄能時身邊往上飄的能量粒子。 */
    private static void drawAura(Graphics2D g, int frame) {
        g.setColor(new Color(255, 220, 80));
        int[][] base = { { 6, 40 }, { 40, 36 }, { 10, 24 }, { 38, 20 }, { 24, 44 } };
        for (int i = 0; i < base.length; i++) {
            int rise = ((frame + i) % 4) * 5;
            g.fillRect(base[i][0], base[i][1] - rise, 2, 2);
        }
    }

    private static void drawSparkles(Graphics2D g, int frame) {
        g.setColor(new Color(150, 255, 150));
        int rise = frame * 4;
        g.fillRect(8, 36 - rise, 2, 2);
        g.fillRect(38, 30 - rise, 2, 2);
        g.fillRect(22, 28 - rise, 2, 2);
        g.setColor(new Color(255, 170, 200));
        g.fillRect(14, 40 - rise, 2, 2);
        g.fillRect(32, 42 - rise, 2, 2);
    }

    // ===================== 立繪（128×256）=====================

    public static BufferedImage portrait(String id) {
        BufferedImage img = new BufferedImage(128, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        CharacterLook look = CharacterLook.of(id);

        // 後髮
        g.setColor(look.hairDark);
        if (CharacterFactory.YUKIRIN.equals(id)) {
            g.fillRect(36, 30, 56, 150);
        } else if (CharacterFactory.HIZUKI.equals(id)) {
            g.fillRect(14, 40, 14, 100);
            g.fillRect(100, 40, 14, 100);
        }
        // 腳
        g.setColor(SKIN);
        g.fillRect(50, 190, 10, 52);
        g.fillRect(68, 190, 10, 52);
        g.setColor(SHOE);
        g.fillRect(48, 240, 14, 10);
        g.fillRect(66, 240, 14, 10);
        // 衣服
        g.setColor(look.outfit);
        g.fillRect(40, 92, 48, 70);
        g.fillRect(34, 150, 60, 44);
        g.setColor(look.outfitDark);
        g.fillRect(34, 188, 60, 6);
        g.fillRect(58, 92, 12, 6);
        // 手
        g.setColor(SKIN);
        g.fillRect(30, 100, 10, 50);
        g.fillRect(88, 100, 10, 50);
        // 頭
        g.setColor(SKIN);
        g.fillRect(40, 30, 48, 56);
        g.setColor(look.hair);
        g.fillRect(36, 20, 56, 18);
        g.fillRect(36, 38, 10, 30);
        g.fillRect(82, 38, 10, 30);
        // 眼睛
        g.setColor(EYE);
        g.fillRect(52, 54, 6, 10);
        g.fillRect(70, 54, 6, 10);
        g.setColor(look.hair);
        g.fillRect(53, 56, 3, 4);
        g.fillRect(71, 56, 3, 4);
        // 嘴
        g.setColor(new Color(220, 120, 120));
        g.fillRect(61, 74, 6, 2);

        // 武器
        if (CharacterFactory.HIZUKI.equals(id)) {
            g.setColor(look.weapon);
            g.fillRect(100, 10, 12, 180);
            g.setColor(look.weaponDark);
            g.fillRect(104, 10, 4, 180);
            g.setColor(look.hair);
            g.fillRect(92, 186, 28, 8);
            g.fillRect(100, 194, 12, 30);
        } else if (CharacterFactory.YUKIRIN.equals(id)) {
            g.setColor(look.weapon);
            g.fillRect(84, 96, 40, 110);
            g.setColor(look.weaponDark);
            g.fillRect(84, 96, 40, 8);
            g.fillRect(100, 110, 8, 80);
            g.fillRect(90, 140, 28, 8);
        } else {
            g.setColor(look.weapon);
            g.fillRect(104, 30, 6, 210);
            g.setColor(look.hair);
            g.fillRect(96, 16, 22, 16);
            g.setColor(new Color(255, 150, 190));
            g.fillRect(44, 14, 8, 8);
            g.fillRect(60, 10, 8, 8);
            g.fillRect(76, 14, 8, 8);
        }
        g.dispose();
        return img;
    }
}
