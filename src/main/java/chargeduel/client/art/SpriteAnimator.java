package chargeduel.client.art;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * 一個角色的戰鬥動畫。
 *
 * 保存「目前動作」和「目前第幾格」。外面每 100ms 呼叫一次 tick() 換下一格，
 * 再呼叫 draw() 畫出來。動畫只負責表演伺服器送來的結果，不影響任何計算。
 *
 * 有 sprite sheet（art/sprites/<id>.png）就從圖上切格子；沒有就畫色塊佔位圖。
 * sprite sheet 規格：每格 48×48，一行一個動作，行的順序就是 Anim 的順序。
 */
public class SpriteAnimator {

    /** 動作：第幾行、幾格、要不要循環播放。 */
    public enum Anim {
        IDLE(0, 4, true),
        CHARGE(1, 4, true),
        ATTACK(2, 6, false),
        DEFEND(3, 4, false),
        HEAL(4, 6, false),
        HURT(5, 3, false),
        DEAD(6, 4, false);

        final int row;
        final int frames;
        final boolean loop;

        Anim(int row, int frames, boolean loop) {
            this.row = row;
            this.frames = frames;
            this.loop = loop;
        }
    }

    public static final int FRAME_SIZE = 48;
    public static final int SCALE = 4;
    public static final int DISPLAY_SIZE = FRAME_SIZE * SCALE;

    private final String characterId;
    private final BufferedImage sheet;
    private final Map<String, BufferedImage> placeholderCache = new HashMap<>();

    private Anim anim = Anim.IDLE;
    private int frame = 0;

    public SpriteAnimator(String characterId) {
        this.characterId = characterId;
        this.sheet = ArtLoader.spriteSheet(characterId);
    }

    /** 從第一格開始播放某個動作。 */
    public void play(Anim next) {
        anim = next;
        frame = 0;
    }

    public Anim getAnim() {
        return anim;
    }

    /** 不循環的動作是否已經播到最後一格。 */
    public boolean isFinished() {
        return !anim.loop && frame >= anim.frames - 1;
    }

    /** 換下一格。不循環的動作播到最後一格就停住。 */
    public void tick() {
        if (frame < anim.frames - 1) {
            frame++;
        } else if (anim.loop) {
            frame = 0;
        }
    }

    /**
     * 畫在 (x, y)，大小 DISPLAY_SIZE × DISPLAY_SIZE。
     * @param mirror true 代表左右翻轉（右邊的角色面向左）
     */
    public void draw(Graphics2D g, int x, int y, boolean mirror) {
        BufferedImage img = currentFrame();
        // 關掉平滑縮放，放大才不會糊
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (mirror) {
            g.drawImage(img, x + DISPLAY_SIZE, y, -DISPLAY_SIZE, DISPLAY_SIZE, null);
        } else {
            g.drawImage(img, x, y, DISPLAY_SIZE, DISPLAY_SIZE, null);
        }
    }

    private BufferedImage currentFrame() {
        if (sheet != null) {
            return sheet.getSubimage(frame * FRAME_SIZE, anim.row * FRAME_SIZE, FRAME_SIZE, FRAME_SIZE);
        }
        String key = anim + "-" + frame;
        return placeholderCache.computeIfAbsent(key,
                k -> PlaceholderArt.spriteFrame(characterId, anim, frame));
    }
}
