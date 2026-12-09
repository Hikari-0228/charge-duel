package chargeduel.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** 開始畫面：標題、名字、伺服器 IP、開始按鈕。 */
public class StartPanel extends JPanel {

    private final JTextField nameField = new JTextField("玩家", 12);
    private final JTextField ipField = new JTextField("127.0.0.1", 12);
    private final JButton startButton = UiStyle.button("開始遊戲", new Color(220, 70, 80));
    private final JLabel statusLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.DAMAGE);

    public StartPanel(MainFrame frame) {
        setBackground(UiStyle.BACKGROUND);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.insets = new Insets(8, 8, 8, 8);

        c.gridy = 0;
        add(UiStyle.label("Charge//Duel", UiStyle.TITLE, UiStyle.ACCENT), c);
        c.gridy = 1;
        c.insets = new Insets(0, 8, 40, 8);
        add(UiStyle.label("蓄能 × 心理戰 雙人對決", UiStyle.NORMAL, UiStyle.TEXT_DIM), c);

        c.insets = new Insets(8, 8, 8, 8);
        c.gridwidth = 1;
        addRow(c, 2, "名字", nameField);
        addRow(c, 3, "伺服器 IP", ipField);

        c.gridx = 0;
        c.gridwidth = 2;
        c.gridy = 4;
        c.insets = new Insets(30, 8, 8, 8);
        startButton.setPreferredSize(new Dimension(240, 56));
        startButton.setFont(UiStyle.LARGE);
        add(startButton, c);
        c.gridy = 5;
        c.insets = new Insets(8, 8, 8, 8);
        add(statusLabel, c);
        c.gridy = 6;
        add(UiStyle.label("同一台電腦測試用 127.0.0.1；兩台電腦請輸入伺服器那台的 IP", UiStyle.SMALL, UiStyle.TEXT_DIM), c);

        startButton.addActionListener(e -> {
            statusLabel.setText(" ");
            frame.connect(nameField.getText(), ipField.getText());
        });
        ipField.addActionListener(e -> startButton.doClick());
    }

    private void addRow(GridBagConstraints c, int row, String label, JTextField field) {
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        add(UiStyle.label(label, UiStyle.NORMAL, UiStyle.TEXT), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.WEST;
        field.setFont(UiStyle.NORMAL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.BORDER),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        add(field, c);
        c.anchor = GridBagConstraints.CENTER;
    }

    void showError(String text) {
        statusLabel.setText(text);
    }

    void setBusy(boolean busy) {
        startButton.setEnabled(!busy);
        startButton.setText(busy ? "連線中…" : "開始遊戲");
    }
}
