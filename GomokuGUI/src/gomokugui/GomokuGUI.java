package gomokugui;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 五子棋图形界面主窗口
 * 使用 BorderLayout：中央为棋盘面板，右侧为控制面板
 * 作为 BoardCallback 和 ControlCallback 的实现，协调游戏逻辑与UI
 */
public class GomokuGUI extends JFrame implements BoardPanel.BoardCallback, ControlPanel.ControlCallback {

    // 游戏逻辑核心
    private GomokuGameGUI game;
    // 棋盘面板（自定义绘制）
    private BoardPanel boardPanel;
    // 控制面板
    private ControlPanel controlPanel;

    /**
     * 程序入口
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GomokuGUI().setVisible(true);
        });
    }

    /**
     * 构造方法：初始化窗口和所有组件
     */
    public GomokuGUI() {
        // 窗口基本设置
        setTitle("五子棋游戏 - Gomoku");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // 创建游戏逻辑对象
        game = new GomokuGameGUI();

        // 创建棋盘面板（中央）
        boardPanel = new BoardPanel(game, this);
        add(boardPanel, BorderLayout.CENTER);

        // 创建控制面板（右侧）
        controlPanel = new ControlPanel(this);
        add(controlPanel, BorderLayout.EAST);

        // 创建菜单栏
        setupMenuBar();

        // 设定窗口大小
        pack();
        setResizable(false);
        setLocationRelativeTo(null); // 窗口居中

        // 添加窗口关闭确认
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        GomokuGUI.this,
                        "确定要退出五子棋游戏吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (choice == JOptionPane.YES_OPTION) {
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    /**
     * 设置菜单栏
     */
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 游戏菜单
        JMenu gameMenu = new JMenu("游戏(G)");
        gameMenu.setMnemonic('G');

        JMenuItem newGameItem = new JMenuItem("新游戏(N)");
        newGameItem.setMnemonic('N');
        newGameItem.addActionListener(e -> onRestart());
        gameMenu.add(newGameItem);

        gameMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("退出(X)");
        exitItem.setMnemonic('X');
        exitItem.addActionListener(e -> {
            WindowEvent wev = new WindowEvent(this, WindowEvent.WINDOW_CLOSING);
            dispatchEvent(wev);
        });
        gameMenu.add(exitItem);

        // 操作菜单
        JMenu actionMenu = new JMenu("操作(A)");
        actionMenu.setMnemonic('A');

        JMenuItem undoItem = new JMenuItem("悔棋(U)");
        undoItem.setMnemonic('U');
        undoItem.addActionListener(e -> onUndo());
        actionMenu.add(undoItem);

        JMenuItem giveUpItem = new JMenuItem("认输(G)");
        giveUpItem.setMnemonic('G');
        giveUpItem.addActionListener(e -> onGiveUp());
        actionMenu.add(giveUpItem);

        JMenuItem pauseItem = new JMenuItem("暂停(P)");
        pauseItem.setMnemonic('P');
        pauseItem.addActionListener(e -> onPause());
        actionMenu.add(pauseItem);

        JMenuItem continueItem = new JMenuItem("继续(C)");
        continueItem.setMnemonic('C');
        continueItem.addActionListener(e -> onContinue());
        actionMenu.add(continueItem);

        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助(H)");
        helpMenu.setMnemonic('H');

        JMenuItem aboutItem = new JMenuItem("关于(A)");
        aboutItem.setMnemonic('A');
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);

        menuBar.add(gameMenu);
        menuBar.add(actionMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // ========== BoardCallback 实现 ==========

    @Override
    public void onPiecePlaced(int row, int col, String result) {
        if (result.equals("win")) {
            // 有人获胜
            String winner = game.getWinnerName();
            controlPanel.updateWinner(winner);
            controlPanel.setGameOver(true);
            JOptionPane.showMessageDialog(this,
                    game.getCurrentPlayerName() + "获胜！\n本局步数：" + game.getStepCount(),
                    "游戏结束",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (result.equals("draw")) {
            // 平局
            controlPanel.updateWinner("平局");
            controlPanel.setGameOver(true);
            JOptionPane.showMessageDialog(this,
                    "棋盘已满，平局！\n本局步数：" + game.getStepCount(),
                    "游戏结束",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (result.equals("ok")) {
            // 落子成功，更新状态
            controlPanel.updateTurn(game.getCurrentPlayer());
        }
        // 其他情况（occupied, gameover, paused, invalid）不做额外处理
    }

    // ========== ControlCallback 实现 ==========

    @Override
    public void onRestart() {
        game.resetGame();
        boardPanel.repaint();
        controlPanel.reset();
    }

    @Override
    public void onEnd() {
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要结束当前游戏吗？",
                "结束确认",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            game.forceEnd();
            controlPanel.setGameOver(true);
            JOptionPane.showMessageDialog(this, "游戏已结束。");
        }
    }

    @Override
    public void onPause() {
        game.setPaused(true);
        controlPanel.setPaused(true);
    }

    @Override
    public void onContinue() {
        game.setPaused(false);
        controlPanel.setPaused(false);
    }

    @Override
    public void onUndo() {
        if (game.undo()) {
            boardPanel.repaint();
            controlPanel.updateTurn(game.getCurrentPlayer());
            controlPanel.updateUndoInfo(game.getBlackUndoLeft(), game.getWhiteUndoLeft());
            JOptionPane.showMessageDialog(this, "悔棋成功！");
        } else {
            JOptionPane.showMessageDialog(this,
                    "悔棋失败！\n可能原因：无棋子可悔、已用完悔棋次数、或游戏已结束。",
                    "悔棋失败",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void onGiveUp() {
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要认输吗？\n" + game.getCurrentPlayerName() + "认输后对方直接获胜。",
                "认输确认",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            String result = game.giveUp();
            if (result.equals("ok")) {
                controlPanel.updateWinner(game.getWinnerName());
                controlPanel.setGameOver(true);
                boardPanel.repaint();
                JOptionPane.showMessageDialog(this,
                        game.getCurrentPlayerName() + "认输，" + game.getWinnerName() + "获胜！");
            }
        }
    }

    @Override
    public void onHistory() {
        String[] history = game.getHistory();
        if (history.length == 0) {
            JOptionPane.showMessageDialog(this, "暂无历史记录。");
            return;
        }
        StringBuilder sb = new StringBuilder("【最近五局记录】\n\n");
        for (int i = 0; i < history.length; i++) {
            sb.append((i + 1)).append(". ").append(history[i]).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "历史记录", JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== 帮助 ==========

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "五子棋游戏 v2.0 (GUI版)\n\n"
                        + "面向对象课程设计\n"
                        + "软件工程254 曹俊东\n"
                        + "学号：202532020435\n"
                        + "指导老师：何正国\n\n"
                        + "2026年7月",
                "关于",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
