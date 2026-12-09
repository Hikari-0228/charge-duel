package chargeduel.client;

import chargeduel.client.art.PortraitView;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/** 結果畫面：勝 / 敗 / 平手、原因、回到開始畫面。 */
public class ResultPanel extends JPanel implements GameModelListener {

    private final JLabel titleLabel = UiStyle.label(" ", UiStyle.font(Font.BOLD, 72), UiStyle.ACCENT);
    private final JLabel reasonLabel = UiStyle.label(" ", UiStyle.LARGE, UiStyle.TEXT);
    private final JLabel hpLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.TEXT_DIM);
    private final PortraitView portrait = new PortraitView();

    public ResultPanel(MainFrame frame, GameModel model) {
        model.addListener(this);
        setBackground(UiStyle.BACKGROUND);
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        portrait.setPreferredSize(new Dimension(300, 0));
        add(portrait, BorderLayout.WEST);

        JPanel right = new JPanel(new GridLayout(4, 1, 10, 10));
        right.setOpaque(false);
        for (JLabel l : new JLabel[] { titleLabel, reasonLabel, hpLabel }) {
            l.setHorizontalAlignment(SwingConstants.CENTER);
            right.add(l);
        }
        JButton back = UiStyle.button("回到開始畫面", new Color(90, 100, 150));
        back.addActionListener(e -> frame.backToStart());
        JPanel buttonRow = new JPanel();
        buttonRow.setOpaque(false);
        back.setPreferredSize(new Dimension(240, 56));
        buttonRow.add(back);
        right.add(buttonRow);
        add(right, BorderLayout.CENTER);
    }

    @Override
    public void onModelChanged(GameModel model, ModelEvent event) {
        if (event != ModelEvent.GAME_OVER) {
            return;
        }
        if (model.isDraw()) {
            titleLabel.setText("平手");
            titleLabel.setForeground(UiStyle.TEXT);
        } else if (model.isWin()) {
            titleLabel.setText("勝利！");
            titleLabel.setForeground(UiStyle.ACCENT);
        } else {
            titleLabel.setText("敗北…");
            titleLabel.setForeground(UiStyle.DAMAGE);
        }
        reasonLabel.setText(model.getGameOverReason());
        hpLabel.setText("你的 HP " + model.getMyHp() + "　／　對手 HP " + model.getOpponentHp());
        portrait.setCharacter(model.getMyCharacterId());
    }
}
