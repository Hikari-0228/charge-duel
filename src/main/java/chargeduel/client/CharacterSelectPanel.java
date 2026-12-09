package chargeduel.client;

import chargeduel.battle.CharacterFactory;
import chargeduel.battle.PassiveSkill;
import chargeduel.client.art.CharacterLook;
import chargeduel.client.art.PortraitView;
import chargeduel.client.art.SpriteAnimator;
import chargeduel.net.Message;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 選角畫面：4×3 共 12 格，只有 3 格可選，其餘顯示「?」。
 * 每個可選角色的格子底下寫名稱和被動效果；點選後右邊顯示立繪，按「確定」送出。
 */
public class CharacterSelectPanel extends JPanel implements GameModelListener {

    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    /** 3 個可選角色放在中間那一排的第 2~4 格。 */
    private static final int FIRST_AVAILABLE_SLOT = 5;

    private final MainFrame frame;
    private final List<Slot> slots = new ArrayList<>();
    private final CountdownLabel countdown = new CountdownLabel();
    private final PortraitView portrait = new PortraitView();
    private final JLabel nameLabel = UiStyle.label(" ", UiStyle.LARGE, UiStyle.TEXT);
    private final JLabel skillLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.TEXT_DIM);
    private final JButton confirmButton = UiStyle.button("確定", new Color(220, 70, 80));

    private String selectedId;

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

        // 右邊：立繪 + 說明 + 確定
        JPanel side = new JPanel(new BorderLayout(8, 8));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(300, 0));
        side.add(portrait, BorderLayout.CENTER);
        JPanel info = new JPanel(new GridLayout(3, 1, 4, 4));
        info.setOpaque(false);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        skillLabel.setHorizontalAlignment(SwingConstants.CENTER);
        info.add(nameLabel);
        info.add(skillLabel);
        info.add(confirmButton);
        side.add(info, BorderLayout.SOUTH);
        add(side, BorderLayout.EAST);

        confirmButton.addActionListener(e -> confirm());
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
            skillLabel.setText(" ");
        } else {
            PassiveSkill skill = CharacterFactory.create(id).getPassiveSkill();
            nameLabel.setText(CharacterFactory.displayName(id));
            skillLabel.setText(skill.getName());
        }
        confirmButton.setEnabled(id != null);
        for (Slot slot : slots) {
            slot.repaint();
        }
    }

    private void confirm() {
        if (selectedId == null) {
            return;
        }
        frame.send(Message.selectCharacter(selectedId));
        frame.showWaiting("已選擇 " + CharacterFactory.displayName(selectedId) + "，等待對手選角…");
    }

    /** 一個角色格子。id 是 null 就是「?」格。 */
    private class Slot extends JPanel {
        private final String id;
        private final SpriteAnimator preview;

        Slot(String id) {
            this.id = id;
            setLayout(new BorderLayout());
            setBackground(UiStyle.PANEL);
            if (id == null) {
                preview = null;
                JLabel q = UiStyle.label("?", UiStyle.TITLE, UiStyle.TEXT_DIM);
                q.setHorizontalAlignment(SwingConstants.CENTER);
                add(q, BorderLayout.CENTER);
                return;
            }
            preview = new SpriteAnimator(id);
            PassiveSkill skill = CharacterFactory.create(id).getPassiveSkill();
            JLabel text = new JLabel("<html><center><b>" + CharacterFactory.displayName(id)
                    + "</b>（" + CharacterFactory.role(id) + "）<br><font size=-1>"
                    + skill.getName() + "：" + skill.getDescription() + "</font></center></html>");
            text.setFont(UiStyle.SMALL);
            text.setForeground(UiStyle.TEXT);
            text.setHorizontalAlignment(SwingConstants.CENTER);
            text.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 4));
            add(text, BorderLayout.SOUTH);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(Slot.this.id);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            boolean selected = id != null && id.equals(selectedId);
            Color border = (id == null) ? UiStyle.BORDER
                    : selected ? UiStyle.ACCENT : CharacterLook.mainColor(id);
            g.setColor(border);
            int thickness = selected ? 4 : 2;
            for (int i = 0; i < thickness; i++) {
                g.drawRect(i, i, getWidth() - 1 - 2 * i, getHeight() - 1 - 2 * i);
            }
            if (preview != null) {
                // 用戰鬥 sprite 的第一格當小頭像，縮小一半顯示
                int size = SpriteAnimator.DISPLAY_SIZE / 2;
                Graphics2D g2 = (Graphics2D) g.create((getWidth() - size) / 2, 6, size, size);
                g2.scale(0.5, 0.5);
                preview.draw(g2, 0, 0, false);
                g2.dispose();
            }
        }
    }
}
