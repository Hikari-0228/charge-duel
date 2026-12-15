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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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

    /** 入場動畫 + VS 播完再告訴伺服器準備好了。 */
    private static final int READY_DELAY_MILLIS = 2400;
    /** 結算動畫：先播 EP 比拼特寫，再揭曉行動。 */
    private static final int REVEAL_DELAY_MILLIS = ArenaPanel.CUTIN_MILLIS;
    private static final int HIT_DELAY_MILLIS = REVEAL_DELAY_MILLIS + 700;
    private static final int SETTLE_DELAY_MILLIS = REVEAL_DELAY_MILLIS + 1400;

    private final MainFrame frame;

    private final HpBar myHpBar = new HpBar(false);
    private final HpBar opponentHpBar = new HpBar(true);
    private final JLabel roundLabel = UiStyle.label(" ", UiStyle.NORMAL_BOLD, UiStyle.TEXT);
    private final JLabel phaseLabel = UiStyle.label(" ", UiStyle.NORMAL, UiStyle.TEXT_DIM);
    /** 正中央大字倒數用的計時器（只是顯示，真正的時間由伺服器控制）。 */
    private Timer centerCountdown;
    private int remaining;

    private final ArenaPanel arena = new ArenaPanel();

    private final JButton chargeButton = UiStyle.button("蓄能！", new Color(230, 150, 30));
    private final JButton attackButton = UiStyle.button("攻擊", new Color(200, 60, 70));
    private final JButton defendButton = UiStyle.button("防禦", new Color(60, 110, 190));
    private final JButton healButton = UiStyle.button("治療", new Color(60, 160, 80));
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

    /**
     * 上方：左右兩條 HP 條平分剩下的寬度，中間固定放回合數。
     * 用 GridBagLayout 的 weightx 讓 HP 條跟著視窗變寬變窄。
     */
    private JPanel buildTop() {
        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(UiStyle.PANEL);
        top.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JPanel center = new JPanel(new GridLayout(2, 1));
        center.setOpaque(false);
        center.setPreferredSize(new Dimension(200, 70));
        roundLabel.setFont(UiStyle.font(java.awt.Font.BOLD, 28));
        for (JLabel l : new JLabel[] { roundLabel, phaseLabel }) {
            l.setHorizontalAlignment(SwingConstants.CENTER);
        }
        center.add(roundLabel);
        center.add(phaseLabel);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        c.weightx = 1;
        c.gridx = 0;
        top.add(myHpBar, c);
        c.weightx = 0;
        c.gridx = 1;
        c.insets = new Insets(0, 16, 0, 16);
        top.add(center, c);
        c.weightx = 1;
        c.gridx = 2;
        c.insets = new Insets(0, 0, 0, 0);
        top.add(opponentHpBar, c);
        return top;
    }

    /**
     * 下方：EP 和四個按鈕用 GridLayout 平均分配寬度，
     * 視窗拉小時按鈕跟著變窄，不會被擠到畫面外。
     */
    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBackground(UiStyle.PANEL);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));
        buttons.setOpaque(false);
        buttons.setPreferredSize(new Dimension(0, 64));
        chargeButton.setFont(UiStyle.LARGE);
        buttons.add(chargeButton);
        for (JButton b : new JButton[] { attackButton, defendButton, healButton }) {
            b.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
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
                arena.setEpText("EP " + model.getMyEp(), "EP ???");
                arena.setLeftGrowth(model.getMyEp());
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
        arena.startEntrance();
        roundLabel.setText("VS");
        phaseLabel.setText("準備開始");
        stopCenterCountdown();
        infoLabel.setText(" ");
        setControls(false, false);

        // 顯示一下 VS 畫面再告訴伺服器準備好了
        later(READY_DELAY_MILLIS, () -> frame.send(Message.ready()));
    }

    private void startPhase(GameModel model) {
        roundLabel.setText("第 " + model.getRound() + " 回合");
        int seconds = model.getPhaseSeconds();
        if (model.getPhase() == Phase.COUNTDOWN) {
            phaseLabel.setText("準備…");
            arena.setEpText(null, null);
            arena.resetGrowth();
            infoLabel.setText("倒數結束後開始狂點「蓄能！」");
            setControls(false, false);
            arena.playBoth(Anim.IDLE);
            startCenterCountdown(seconds, "第 " + model.getRound() + " 回合", UiStyle.ACCENT);
        } else if (model.getPhase() == Phase.CHARGE) {
            phaseLabel.setText("蓄能中");
            infoLabel.setText(" ");
            arena.setEpText("EP 0", "EP ???");
            setControls(true, false);
            arena.playBoth(Anim.CHARGE);
            startCenterCountdown(seconds, "蓄能！狂點！", new Color(255, 170, 40));
        } else if (model.getPhase() == Phase.ACTION) {
            phaseLabel.setText("選擇行動");
            infoLabel.setText("EP 已鎖定！時間到沒選會自動防禦。");
            setControls(false, true);
            arena.playBoth(Anim.IDLE);
            startCenterCountdown(seconds, "選擇行動！", new Color(120, 200, 255));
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
        stopCenterCountdown();
        phaseLabel.setText("結算");

infoLabel.setText(" ");

        // 0. EP 比拼特寫：EP 高的一方放大登場；頭上同時顯示雙方 EP
        arena.setEpText("EP " + me.getEp(), "EP " + opp.getEp());
        arena.showEpCutIn(me.getEp(), opp.getEp());

        // 1. 雙方同時播自己的行動動畫，頭上跳出大字
        later(REVEAL_DELAY_MILLIS, () -> {
            arena.setEpText(null, null);
            arena.resetGrowth();
            infoLabel.setText("<html><center>你：" + Texts.action(me.getAction()) + "（EP " + me.getEp() + "）"
                    + "　VS　對手：" + Texts.action(opp.getAction()) + "（EP " + opp.getEp() + "）<br>"
                    + "你受到 " + me.getDamageTaken() + " 傷害、回復 " + me.getHeal()
                    + "　｜　對手受到 " + opp.getDamageTaken() + " 傷害、回復 " + opp.getHeal()
                    + "</center></html>");
            // 攻擊的一方衝過去（先跑步姿勢，到了才揮武器），沒攻擊的一方後退並做自己的動作
            boolean meAttacks = me.getAction() == Action.ATTACK;
            boolean oppAttacks = opp.getAction() == Action.ATTACK;
            arena.startMoves(meAttacks, oppAttacks);
            arena.play(true, meAttacks ? Anim.CHARGE : animOf(me.getAction()));
            arena.play(false, oppAttacks ? Anim.CHARGE : animOf(opp.getAction()));
            later(ArenaPanel.DASH_ARRIVE, () -> {
                if (meAttacks) arena.play(true, Anim.ATTACK);
                if (oppAttacks) arena.play(false, Anim.ATTACK);
            });
            arena.showActions(Texts.action(me.getAction()) + "！", actionColor(me.getAction()),
                    Texts.action(opp.getAction()) + "！", actionColor(opp.getAction()));
            if (me.isAttackBoosted()) arena.addText(true, "背水一戰！", UiStyle.ACCENT);
            if (opp.isAttackBoosted()) arena.addText(false, "背水一戰！", UiStyle.ACCENT);
        });

        // 2. 受傷的一方播 Hurt、飄數字、更新 HP 條
        later(HIT_DELAY_MILLIS, () -> {
            showHit(true, me);
            showHit(false, opp);
            if (me.getDamageTaken() > 0 || opp.getDamageTaken() > 0) {
                arena.shake();
            }
            myHpBar.setHp(model.getMyHp(), CharacterFactory.MAX_HP);
            opponentHpBar.setHp(model.getOpponentHp(), CharacterFactory.MAX_HP);
        });

        // 3. 回到 Idle，死亡則播 Dead 停在最後一格
        later(SETTLE_DELAY_MILLIS, () -> {
            arena.play(true, me.isAlive() ? Anim.IDLE : Anim.DEAD);
            arena.play(false, opp.isAlive() ? Anim.IDLE : Anim.DEAD);
            if (!me.isAlive() || !opp.isAlive()) {
                arena.setCenter("K.O.", "", UiStyle.DAMAGE);
            }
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

    private static Color actionColor(Action action) {
        switch (action) {
            case ATTACK: return new Color(255, 90, 90);
            case HEAL: return new Color(110, 230, 120);
            default: return new Color(110, 170, 255);
        }
    }

    // ===== 正中央大字倒數 =====

    /** 從 seconds 開始每秒減 1，顯示在舞台正中央；數到 0 就收起來。 */
    private void startCenterCountdown(int seconds, String subtitle, Color color) {
        stopCenterCountdown();
        remaining = seconds;
        arena.setCenter(String.valueOf(remaining), subtitle, color);
        centerCountdown = new Timer(1000, e -> {
            remaining--;
            if (remaining <= 0) {
                stopCenterCountdown();
            } else {
                arena.setCenter(String.valueOf(remaining), subtitle, color);
            }
        });
        centerCountdown.start();
    }

    private void stopCenterCountdown() {
        if (centerCountdown != null) {
            centerCountdown.stop();
            centerCountdown = null;
        }
        arena.clearCenter();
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
