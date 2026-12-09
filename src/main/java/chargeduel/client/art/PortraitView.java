package chargeduel.client.art;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * 顯示角色立繪（128×256）。依元件大小等比放大，用最近鄰縮放保持像素感。
 * 沒有立繪檔就顯示色塊佔位圖。
 */
public class PortraitView extends JComponent {

    private BufferedImage image;

    public PortraitView() {
        setPreferredSize(new Dimension(256, 512));
    }

    /** 換角色；傳 null 代表不顯示。 */
    public void setCharacter(String characterId) {
        if (characterId == null) {
            image = null;
        } else {
            BufferedImage art = ArtLoader.portrait(characterId);
            image = (art != null) ? art : PlaceholderArt.portrait(characterId);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (image == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double scale = Math.min((double) getWidth() / image.getWidth(),
                (double) getHeight() / image.getHeight());
        int w = (int) (image.getWidth() * scale);
        int h = (int) (image.getHeight() * scale);
        g.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
    }
}
