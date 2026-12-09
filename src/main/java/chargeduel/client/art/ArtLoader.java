package chargeduel.client.art;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 讀取美術素材。素材放在 src/main/resources/art/ 底下：
 *   art/portraits/<角色ID>.png  立繪，128×256
 *   art/sprites/<角色ID>.png    戰鬥 sprite sheet，每格 48×48，一行一個動作
 *
 * 找不到檔案就回傳 null，畫面會改畫色塊佔位圖，所以沒有素材也能玩。
 */
public final class ArtLoader {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private ArtLoader() {
    }

    public static BufferedImage portrait(String characterId) {
        return load("/art/portraits/" + characterId + ".png");
    }

    public static BufferedImage spriteSheet(String characterId) {
        return load("/art/sprites/" + characterId + ".png");
    }

    private static synchronized BufferedImage load(String path) {
        if (CACHE.containsKey(path)) {
            return CACHE.get(path);
        }
        BufferedImage image = null;
        try (InputStream in = ArtLoader.class.getResourceAsStream(path)) {
            if (in != null) {
                image = ImageIO.read(in);
            }
        } catch (IOException e) {
            System.err.println("讀取素材失敗：" + path);
        }
        CACHE.put(path, image);
        return image;
    }
}
