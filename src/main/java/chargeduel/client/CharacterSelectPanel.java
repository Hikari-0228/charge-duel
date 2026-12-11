package chargeduel.client;

import chargeduel.battle.CharacterFactory;
import chargeduel.battle.PassiveSkill;
import chargeduel.client.art.CharacterLook;
import chargeduel.client.art.PortraitView;
import chargeduel.client.art.SpriteAnimator;
import chargeduel.client.art.SpriteAnimator.Anim;
import chargeduel.net.Message;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 選角畫面：4×3 共 12 格，只有 3 格可選，其餘顯示「?」。
 * 格子裡只放角色小人和名字；點選後右邊顯示會動的立繪，
 * 被動技能說明放在立繪底下，按「確定」送出。
 */
public class CharacterSelectPanel extends JPanel implements GameModelListener {

    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    /** 3 個可選角色放在中間那一排的第 2~4 格。 */
    private static final int FIRST_AVAILABLE_SLOT = 5;
    /** 說明文字的寬度（像素），超過會自動換行。 */
    private static final int INFO_WIDTH = 320;

    private final MainFrame frame;
    private final List<Slot> slots = new ArrayList<>();
    private final CountdownLabel countdown = new CountdownLabel();
    private final PortraitView portrait = new PortraitView();
    private final JLabel nameLabel = centered(UiStyle.font(Font.BOLD, 32), UiStyle.TEXT);
    private final JLabel skillNameLabel = centered(UiStyle.font(Font.BOLD, 24), UiStyle.ACCENT);
    private final JLabel skillDescLabel = centered(UiStyle.font(Font.BOLD, 20), UiStyle.TEXT);
    private final JButton confirmButton = UiStyle.button("確定", new Color(220, 70, 80));

    private String selectedId;
    /** 每個角色下一次要說第幾句台詞。 */
    private final java.util.Map<String, Integer> lineIndex = new java.util.HashMap<>();

    public CharacterSelectPanel(MainFrame frame, GameModel model) {
        this.frame = frame;
        model.addListener(this);
        setBackground(UiStyle.BACKGROUND);
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // 上方：標題 + 倒數
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiStyle.label("選擇角色", UiStyle.LARGE, UiStyle.TEXT), BorderLayout.WEST);
        top.add(countdown, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // 中間：角色格子
        JPanel grid = new JPanel(new GridLayout(ROWS, COLUMNS, 10, 10));
        grid.setOpaque(false);
        for (int i = 0; i < COLUMNS * ROWS; i++) {
            int index = i - FIRST_AVAILABLE_SLOT;
            String id = (index >= 0 && index < CharacterFactory.AVAILABLE_IDS.length)
                    ? CharacterFactory.AVAILABLE_IDS[index] : null;
            Slot slot = new Slot(id);
            slots.add(slot);
            grid.add(slot);
        }
        add(grid, BorderLayout.CENTER);

        // 右邊：立繪 → 名字 → 技能名稱 → 技能說明 → 確定
        JPanel side = new JPanel(new BorderLayout(8, 8));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(INFO_WIDTH + 40, 0));
        side.add(portrait, BorderLayout.CENTER);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        for (JLabel l : new JLabel[] { nameLabel, skillNameLabel, skillDescLabel }) {
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            info.add(l);
            info.add(javax.swing.Box.createVerticalStrut(6));
        }
        confirmButton.setFont(UiStyle.LARGE);
        confirmButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmButton.setMaximumSize(new Dimension(INFO_WIDTH, 60));
        info.add(javax.swing.Box.createVerticalStrut(6));
        info.add(confirmButton);
        side.add(info, BorderLayout.SOUTH);
        add(side, BorderLayout.EAST);

        confirmButton.addActionListener(e -> confirm());

        // 每 100ms 讓格子裡的小人動一格
        new Timer(100, e -> {
            for (Slot slot : slots) {
                slot.tick();
            }
        }).start();
    }

    private static JLabel centered(Font font, Color color) {
        JLabel l = UiStyle.label(" ", font, color);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    @Override
    public void onModelChanged(GameModel model, ModelEvent event) {
        if (event == ModelEvent.SELECT_STARTED) {
            select(null);
            countdown.start(model.getPhaseSeconds());
        } else if (event == ModelEvent.MATCH_STARTED) {
            countdown.stop();
        }
    }

    private void select(String id) {
        selectedId = id;
        portrait.setCharacter(id);
        if (id == null) {
            nameLabel.setText("請選擇角色");
            skillNameLabel.setText(" ");
            skillDescLabel.setText(" ");
        } else {
            PassiveSkill skill = CharacterFactory.create(id).getPassiveSkill();
            nameLabel.setText(CharacterFactory.displayName(id));
            nameLabel.setForeground(CharacterLook.mainColor(id));
            skillNameLabel.setText("【" + CharacterFactory.role(id) + "】被動：" + skill.getName());
            // 用 HTML 設定寬度，文字太長會自動換行
            skillDescLabel.setText(wrap(skill.getDescription(), skillDescLabel));
            portrait.pop();

            // 角色說話：每點一次換下一句
            int n = lineIndex.getOrDefault(id, 0);
            portrait.say(CharacterLines.get(id, n), CharacterLook.mainColor(id));
            lineIndex.put(id, n + 1);
        }
        confirmButton.setEnabled(id != null);
        for (Slot slot : slots) {
            slot.onSelectionChanged();
        }
    }

    /**
     * 中文句子沒有空白，Swing 的 HTML 不會自動換行，
     * 所以這裡自己量字寬，超過 INFO_WIDTH 就插入 <br>。
     */
    private static String wrap(String text, JLabel label) {
        java.awt.FontMetrics fm = label.getFontMetrics(label.getFont());
        StringBuilder html = new StringBuilder("<html><center>");
        for (String line : TextWrap.wrap(text, fm, INFO_WIDTH)) {
            html.append(escape(line)).append("<br>");
        }
        return html.append("</center></html>").toString();
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void confirm() {
        if (selectedId == null) {
            return;
        }
        frame.send(Message.selectCharacter(selectedId));
        frame.showWaiting("已選擇 " + CharacterFactory.displayName(selectedId) + "，等待對手選角…");
    }

    /** 各角色被點選時播的招牌動作。 */
    private static Anim signatureAnim(String id) {
        switch (id) {
            case CharacterFactory.YUKIRIN: return Anim.DEFEND;
            case CharacterFactory.WAKABA: return Anim.HEAL;
            default: return Anim.ATTACK;
        }
    }

    /** 一個角色格子。id 是 null 就是「?」格。 */
    private class Slot extends JPanel {
        private final String id;
        private final SpriteAnimator sprite;
        private boolean hover = false;

        Slot(String id) {
            this.id = id;
            setLayout(new BorderLayout());
            setBackground(UiStyle.PANEL);
            if (id == null) {
                sprite = null;
                JLabel q = UiStyle.label("?", UiStyle.TITLE, UiStyle.TEXT_DIM);
                q.setHorizontalAlignment(SwingConstants.CENTER);
                add(q, BorderLayout.CENTER);
                return;
            }
            sprite = new SpriteAnimator(id);
            JLabel text = new JLabel("<html><center>" + CharacterFactory.displayName(id)
                    + "<br><font color='#aab0cc'>" + CharacterFactory.role(id) + "</font></center></html>");
            text.setFont(UiStyle.font(Font.BOLD, 20));
            text.setForeground(UiStyle.TEXT);
            text.setHorizontalAlignment(SwingConstants.CENTER);
            text.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 4));
            add(text, BorderLayout.SOUTH);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(Slot.this.id);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void tick() {
            if (sprite == null) {
                return;
            }
            sprite.tick();
            // 招牌動作播完就回到待機
            if (sprite.isFinished()) {
                sprite.play(Anim.IDLE);
            }
            repaint();
        }

        void onSelectionChanged() {
            if (sprite != null && id.equals(selectedId)) {
                sprite.play(signatureAnim(id));
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            boolean selected = id != null && id.equals(selectedId);
            if (selected || hover) {
                // 選中或滑鼠移上去時，底色帶一點角色色
                Color c = CharacterLook.mainColor(id);
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), selected ? 70 : 35));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            Color border = (id == null) ? UiStyle.BORDER
                    : selected ? UiStyle.ACCENT : CharacterLook.mainColor(id);
            if (hover && !selected) {
                // 滑鼠移上去：邊框變亮並向內發光，亮度隨時間呼吸閃爍
                double pulse = 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 150.0);
                Color c = CharacterLook.mainColor(id).brighter();
                for (int i = 0; i < 12; i++) {
                    int alpha = (int) (pulse * 230 * (1 - i / 12.0));
                    g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
                    g.drawRect(i, i, getWidth() - 1 - 2 * i, getHeight() - 1 - 2 * i);
                }
            } else {
                g.setColor(border);
                int thickness = selected ? 5 : 2;
                for (int i = 0; i < thickness; i++) {
                    g.drawRect(i, i, getWidth() - 1 - 2 * i, getHeight() - 1 - 2 * i);
                }
            }
            if (sprite != null) {
                // 小人大小跟著格子縮放：最大 ×3，不能蓋到下面的名字
                int textHeight = getComponent(0).getHeight();
                int size = Math.min(SpriteAnimator.DISPLAY_SIZE * 3 / 4,
                        Math.min(getWidth() - 8, getHeight() - textHeight - 8));
                size = Math.max(size, 24);
                double scale = size / (double) SpriteAnimator.DISPLAY_SIZE;
                Graphics2D g2 = (Graphics2D) g.create((getWidth() - size) / 2, 4, size, size);
                g2.scale(scale, scale);
                sprite.draw(g2, 0, 0, false);
                g2.dispose();
            }
        }
    }
}
