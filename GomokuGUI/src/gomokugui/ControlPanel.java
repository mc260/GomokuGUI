package gomokugui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;

/**
 * 控制面板
 * 包含当前回合状态、上一局赢家、功能按钮、帮助信息等
 */
public class ControlPanel extends JPanel {
    // 状态标签
    private JLabel turnLabel;       // 当前回合状态
    private JLabel lastWinnerLabel; // 上一局赢家
    private JLabel undoInfoLabel;   // 悔棋次数信息

    // 功能按钮
    private JButton restartBtn;     // 重新开始
    private JButton endBtn;         // 结束游戏
    private JButton pauseBtn;       // 暂停
    private JButton continueBtn;    // 继续
    private JButton undoBtn;        // 悔棋
    private JButton giveUpBtn;      // 认输
    private JButton historyBtn;     // 查看历史
    private JButton helpBtn;        // 帮助

    // 帮助信息文本区域（初始隐藏）
    private JTextArea helpTextArea;
    private JScrollPane helpScrollPane;

    // 宽度常量
    private static final int PANEL_WIDTH = 200;
    private static final int BUTTON_WIDTH = 180;
    private static final int BUTTON_HEIGHT = 40;

    // 回调接口
    public interface ControlCallback {
        void onRestart();
        void onEnd();
        void onPause();
        void onContinue();
        void onUndo();
        void onGiveUp();
        void onHistory();
    }

    /**
     * 构造方法
     */
    public ControlPanel(ControlCallback callback) {
        // 设置面板布局
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(PANEL_WIDTH, 600));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 设置字体
        Font labelFont = new Font("微软雅黑", Font.BOLD, 14);
        Font infoFont = new Font("微软雅黑", Font.PLAIN, 12);

        // ===== 状态显示区 =====
        JLabel statusTitle = new JLabel("【游戏状态】");
        statusTitle.setFont(labelFont);
        statusTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(statusTitle);
        add(Box.createVerticalStrut(10));

        turnLabel = new JLabel("黑棋回合");
        turnLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        turnLabel.setForeground(Color.RED);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(turnLabel);
        add(Box.createVerticalStrut(5));

        lastWinnerLabel = new JLabel("上一局赢家：无");
        lastWinnerLabel.setFont(infoFont);
        lastWinnerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(lastWinnerLabel);
        add(Box.createVerticalStrut(5));

        undoInfoLabel = new JLabel("黑悔棋1次 | 白悔棋1次");
        undoInfoLabel.setFont(infoFont);
        undoInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(undoInfoLabel);
        add(Box.createVerticalStrut(15));

        // ===== 按钮区 =====
        // 公共按钮尺寸
        Dimension btnSize = new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT);
        Dimension maxBtnSize = new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT);

        restartBtn = createButton("重新开始", maxBtnSize);
        restartBtn.addActionListener(e -> callback.onRestart());
        add(restartBtn);
        add(Box.createVerticalStrut(8));

        endBtn = createButton("结束游戏", maxBtnSize);
        endBtn.addActionListener(e -> callback.onEnd());
        add(endBtn);
        add(Box.createVerticalStrut(8));

        pauseBtn = createButton("暂  停", maxBtnSize);
        pauseBtn.addActionListener(e -> callback.onPause());
        add(pauseBtn);
        add(Box.createVerticalStrut(8));

        continueBtn = createButton("继  续", maxBtnSize);
        continueBtn.addActionListener(e -> callback.onContinue());
        continueBtn.setEnabled(false);
        add(continueBtn);
        add(Box.createVerticalStrut(8));

        undoBtn = createButton("悔  棋", maxBtnSize);
        undoBtn.addActionListener(e -> callback.onUndo());
        add(undoBtn);
        add(Box.createVerticalStrut(8));

        giveUpBtn = createButton("认  输", maxBtnSize);
        giveUpBtn.addActionListener(e -> callback.onGiveUp());
        add(giveUpBtn);
        add(Box.createVerticalStrut(8));

        historyBtn = createButton("历史记录", maxBtnSize);
        historyBtn.addActionListener(e -> callback.onHistory());
        add(historyBtn);
        add(Box.createVerticalStrut(8));

        helpBtn = createButton("帮  助", maxBtnSize);
        helpBtn.addActionListener(e -> toggleHelp());
        add(helpBtn);
        add(Box.createVerticalStrut(10));

        // ===== 帮助信息文本区域（初始隐藏） =====
        helpTextArea = new JTextArea();
        helpTextArea.setText(getHelpText());
        helpTextArea.setEditable(false);
        helpTextArea.setFont(new Font("宋体", Font.PLAIN, 12));
        helpTextArea.setLineWrap(true);
        helpTextArea.setWrapStyleWord(true);
        helpTextArea.setBackground(new Color(255, 255, 225)); // 浅黄色背景

        helpScrollPane = new JScrollPane(helpTextArea);
        helpScrollPane.setPreferredSize(new Dimension(BUTTON_WIDTH, 150));
        helpScrollPane.setMaximumSize(new Dimension(BUTTON_WIDTH, 200));
        helpScrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        helpScrollPane.setVisible(false); // 初始隐藏
        add(helpScrollPane);
    }

    /**
     * 创建统一样式的按钮
     */
    private JButton createButton(String text, Dimension size) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(size);
        btn.setPreferredSize(size);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        return btn;
    }

    /**
     * 切换帮助信息显示/隐藏
     */
    private void toggleHelp() {
        boolean visible = !helpScrollPane.isVisible();
        helpScrollPane.setVisible(visible);
        // 需要重新布局
        revalidate();
        repaint();
    }

    /**
     * 更新回合显示
     */
    public void updateTurn(int currentPlayer) {
        if (currentPlayer == 1) {
            turnLabel.setText("黑棋回合");
            turnLabel.setForeground(Color.BLACK);
        } else {
            turnLabel.setText("白棋回合");
            turnLabel.setForeground(new Color(0, 100, 200));
        }
    }

    /**
     * 更新赢家显示
     */
    public void updateWinner(String winnerName) {
        lastWinnerLabel.setText("上一局赢家：" + winnerName);
    }

    /**
     * 更新悔棋次数显示
     */
    public void updateUndoInfo(int blackUndo, int whiteUndo) {
        undoInfoLabel.setText("黑悔棋" + blackUndo + "次 | 白悔棋" + whiteUndo + "次");
    }

    /**
     * 设置暂停状态
     */
    public void setPaused(boolean paused) {
        pauseBtn.setEnabled(!paused);
        continueBtn.setEnabled(paused);
    }

    /**
     * 设置所有按钮的启用状态（游戏结束后禁用操作按钮）
     */
    public void setGameOver(boolean over) {
        pauseBtn.setEnabled(!over);
        continueBtn.setEnabled(false);
        undoBtn.setEnabled(!over);
        giveUpBtn.setEnabled(!over);
    }

    /**
     * 重置到初始状态
     */
    public void reset() {
        turnLabel.setText("黑棋回合");
        turnLabel.setForeground(Color.BLACK);
        pauseBtn.setEnabled(true);
        continueBtn.setEnabled(false);
        undoBtn.setEnabled(true);
        giveUpBtn.setEnabled(true);
        undoInfoLabel.setText("黑悔棋1次 | 白悔棋1次");
    }

    private String getHelpText() {
        return "【五子棋游戏帮助】\n\n"
                + "1. 黑棋先行，轮流落子\n"
                + "2. 鼠标点击棋盘交叉点落子\n"
                + "3. 横、竖、斜任一方连成五子即获胜\n"
                + "4. 点击「悔棋」可撤销上一步（每方限1次）\n"
                + "5. 点击「认输」则对方直接获胜\n"
                + "6. 点击「暂停」暂停游戏\n"
                + "7. 点击「继续」恢复游戏\n"
                + "8. 点击「重新开始」开始新一局\n"
                + "9. 点击「历史记录」查看最近五局\n";
    }
}
