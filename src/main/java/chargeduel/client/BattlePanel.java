package chargeduel.client;

import chargeduel.battle.Action;
import chargeduel.battle.CharacterFactory;
import chargeduel.battle.PlayerResult;
import chargeduel.client.art.SpriteAnimator.Anim;
import chargeduel.net.Message;
import chargeduel.net.Phase;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * 戰鬥畫面。
 *   上方：雙方 HP 條、回合數、階段、倒數
 *   中間：ArenaPanel（角色動畫）
 *   下方：EP、蓄能按鈕、Attack / Defend / Heal 按鈕、本回合說明
 *
 * 按鈕只負責「送訊息給伺服器」；畫面上的數字都等伺服器回覆後才更新。
 */
public class BattlePanel extends JPanel implements GameModelListener {

    private static final int READY_DELAY_MILLIS = 1500;
    private static final int HIT_DELAY_MILLIS = 700;
    private static final int SETTLE_DELAY_MILLIS = 1400;

    private final MainFrame frame;

    private final HpBar myHpBar = new HpBar(false);
    private final HpBar opponentHpBar = new HpBar(true);
    private final JLabel roundLabel = UiStyle.label(" ", UiStyle.NORMAL_BOLD, UiStyle.TEXT);
    private final JLabel phaseLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.TEXT_DIM);
    private final CountdownLabel countdown = new CountdownLabel();

    private final ArenaPanel arena = new ArenaPanel();

    private final JLabel epLabel = UiStyle.label("EP 0", UiStyle.LARGE, UiStyle.ACCENT);
    private final JButton chargeButton = UiStyle.button("蓄能！", new Color(230, 150, 30));
    private final JButton attackButton = UiStyle.button("攻擊 Attack", new Color(200, 60, 70));
    private final JButton defendButton = UiStyle.button("防禦 Defend", new Color(60, 110, 190));
    private final JButton healButton = UiStyle.button("治療 Heal", new Color(60, 160, 80));
    private final JLabel infoLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.TEXT);

    public BattlePanel(MainFrame frame, GameModel model) {
        this.frame = frame;
        model.addListener(this);
        setBackground(UiStyle.BACKGROUND);
        setLayout(new BorderLayout());

        add(buildTop(), BorderLayout.NORTH);
        add(arena, BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        chargeButton.addActionListener(e -> frame.send(Message.chargeClick()));
        attackButton.addActionListener(e -> submit(Action.ATTACK));
        defendButton.addActionListener(e -> submit(Action.DEFEND));
        healButton.addActionListener(e -> submit(Action.HEAL));
        setControls(false, false);
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(20, 0));
        top.setBackground(UiStyle.PANEL);
        top.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JPanel center = new JPanel(new GridLayout(3, 1));
        center.setOpaque(false);
        center.setPreferredSize(new Dimension(220, 90));
        for (JLabel l : new JLabel[] { roundLabel, phaseLabel }) {
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        center.add(roundLabel);
        center.add(phaseLabel);
        center.add(countdown);
        top.add(myHpBar, BorderLayout.WEST);
        top.add(center, BorderLayout.CENTER);
        top.add(opponentHpBar, BorderLayout.EAST);
        return top;
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBackground(UiStyle.PANEL);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        chargeButton.setFont(UiStyle.LARGE);
        chargeButton.setPreferredSize(new Dimension(200, 64));
        epLabel.setPreferredSize(new Dimension(120, 64));
        buttons.add(epLabel);
        buttons.add(chargeButton);
        for (JButton b : new JButton[] { attackButton, defendButton, healButton }) {
            b.setPreferredSize(new Dimension(160, 64));
            buttons.add(b);
        }
        bottom.add(buttons, BorderLayout.CENTER);
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoLabel.setPreferredSize(new Dimension(0, 48)); // 固定高度，文字行數變化時畫面不會跳
        bottom.add(infoLabel, BorderLayout.SOUTH);
        return bottom;
    }

    // ===== 收到 GameModel 通知 =====

    @Override
    public void onModelChanged(GameModel model, ModelEvent event) {
        switch (event) {
            case MATCH_STARTED:
                startMatch(model);
                break;
            case PHASE_STARTED:
                startPhase(model);
                break;
            case EP_UPDATED:
                epLabel.setText("EP " + model.getMyEp());
                break;
            case ROUND_RESULT:
                showRoundResult(model);
                break;
            default:
                break;
        }
    }

    private void startMatch(GameModel model) {
        String myId = model.getMyCharacterId();
        String oppId = model.getOpponentCharacterId();
        myHpBar.setTitle(model.getMyName() + "｜" + CharacterFactory.displayName(myId));
        opponentHpBar.setTitle(CharacterFactory.displayName(oppId) + "｜" + model.getOpponentName());
        myHpBar.setHp(100, CharacterFactory.MAX_HP);
        opponentHpBar.setHp(100, CharacterFactory.MAX_HP);
        arena.setCharacters(myId, oppId);
        roundLabel.setText("VS");
        phaseLabel.setText("準備開始");
        countdown.stop();
        epLabel.setText("EP 0");
        infoLabel.setText(" ");
        setControls(false, false);

        // 顯示一下 VS 畫面再告訴伺服器準備好了
        later(READY_DELAY_MILLIS, () -> frame.send(Message.ready()));
    }

    private void startPhase(GameModel model) {
        roundLabel.setText("第 " + model.getRound() + " 回合");
        countdown.start(model.getPhaseSeconds());
        if (model.getPhase() == Phase.CHARGE) {
            phaseLabel.setText("蓄能！狂點按鈕");
            epLabel.setText("EP 0");
            infoLabel.setText(" ");
            setControls(true, false);
            arena.playBoth(Anim.CHARGE);
        } else if (model.getPhase() == Phase.ACTION) {
            phaseLabel.setText("選擇行動");
            infoLabel.setText("EP 已鎖定：" + model.getMyEp() + "。時間到沒選會自動防禦。");
            setControls(false, true);
            arena.playBoth(Anim.IDLE);
        }
    }

    private void submit(Action action) {
        frame.send(Message.submitAction(action));
        setControls(false, false);
        infoLabel.setText("你選了「" + Texts.action(action) + "」，等待對手…");
    }

    // ===== 回合結果動畫 =====

    private void showRoundResult(GameModel model) {
        PlayerResult me = model.getMyResult();
        PlayerResult opp = model.getOpponentResult();
        setControls(false, false);
        countdown.stop();
        phaseLabel.setText("結算");

        infoLabel.setText("<html><center>你：" + Texts.action(me.getAction()) + "（EP " + me.getEp() + "）"
                + "　VS　對手：" + Texts.action(opp.getAction()) + "（EP " + opp.getEp() + "）<br>"
                + "你受到 " + me.getDamageTaken() + " 傷害、回復 " + me.getHeal()
                + "　｜　對手受到 " + opp.getDamageTaken() + " 傷害、回復 " + opp.getHeal()
                + "</center></html>");

        // 1. 雙方同時播自己的行動動畫
        arena.play(true, animOf(me.getAction()));
        arena.play(false, animOf(opp.getAction()));
        if (me.isAttackBoosted()) arena.addText(true, "背水一戰！", UiStyle.ACCENT);
        if (opp.isAttackBoosted()) arena.addText(false, "背水一戰！", UiStyle.ACCENT);

        // 2. 受傷的一方播 Hurt、飄數字、更新 HP 條
        later(HIT_DELAY_MILLIS, () -> {
            showHit(true, me);
            showHit(false, opp);
            myHpBar.setHp(model.getMyHp(), CharacterFactory.MAX_HP);
            opponentHpBar.setHp(model.getOpponentHp(), CharacterFactory.MAX_HP);
        });

        // 3. 回到 Idle，死亡則播 Dead 停在最後一格
        later(SETTLE_DELAY_MILLIS, () -> {
            arena.play(true, me.isAlive() ? Anim.IDLE : Anim.DEAD);
            arena.play(false, opp.isAlive() ? Anim.IDLE : Anim.DEAD);
        });
    }

    private void showHit(boolean leftSide, PlayerResult r) {
        if (r.getDamageTaken() > 0) {
            arena.play(leftSide, Anim.HURT);
            arena.addText(leftSide, "-" + r.getDamageTaken(), UiStyle.DAMAGE);
        }
        if (r.isLastStandTriggered()) {
            arena.addText(leftSide, "最後防線！", UiStyle.ACCENT);
        }
        if (r.getHeal() > 0 && r.isAlive()) {
            arena.addText(leftSide, "+" + r.getHeal(), UiStyle.HEAL);
        }
    }

    private static Anim animOf(Action action) {
        switch (action) {
            case ATTACK: return Anim.ATTACK;
            case HEAL: return Anim.HEAL;
            default: return Anim.DEFEND;
        }
    }

    // ===== 小工具 =====

    private void setControls(boolean charge, boolean actions) {
        chargeButton.setEnabled(charge);
        attackButton.setEnabled(actions);
        defendButton.setEnabled(actions);
        healButton.setEnabled(actions);
    }

    /** 幾毫秒後在 EDT 上執行一次。 */
    private static void later(int millis, Runnable task) {
        Timer t = new Timer(millis, e -> task.run());
        t.setRepeats(false);
        t.start();
    }
}
