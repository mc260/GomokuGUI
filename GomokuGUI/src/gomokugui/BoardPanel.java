package gomokugui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 自定义棋盘面板
 * 重写 paintComponent 方法，绘制棋盘网格、星位标记、棋子
 * 处理鼠标点击落子事件
 */
public class BoardPanel extends JPanel {
    // 格子大小（像素）
    public static final int CELL_SIZE = 40;
    // 边距（像素），给坐标标注留空间
    public static final int MARGIN = 30;
    // 棋盘大小（交叉点数量）
    private int boardSize = 15;

    // 棋盘背景颜色：木质色
    private static final Color BOARD_COLOR = new Color(222, 184, 135);
    // 网格线颜色
    private static final Color LINE_COLOR = Color.BLACK;
    // 星位颜色
    private static final Color STAR_COLOR = Color.BLACK;

    // 游戏逻辑引用
    private GomokuGameGUI game;
    // 回调接口，用于通知主窗口落子结果
    private BoardCallback callback;

    // 棋盘像素尺寸
    private int boardWidth;
    private int boardHeight;

    /**
     * 落子结果回调接口
     */
    public interface BoardCallback {
        void onPiecePlaced(int row, int col, String result);
    }

    /**
     * 构造方法
     * @param game 游戏逻辑对象
     * @param callback 落子回调
     */
    public BoardPanel(GomokuGameGUI game, BoardCallback callback) {
        this.game = game;
        this.callback = callback;

        // 计算棋盘像素大小
        boardWidth = 2 * MARGIN + CELL_SIZE * (boardSize - 1);
        boardHeight = 2 * MARGIN + CELL_SIZE * (boardSize - 1);

        // 设置面板首选大小
        setPreferredSize(new java.awt.Dimension(boardWidth, boardHeight));
        // 设置背景颜色
        setBackground(BOARD_COLOR);

        // 添加鼠标点击事件
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    /**
     * 将鼠标像素坐标转换为棋盘坐标并落子
     */
    private void handleMouseClick(int mouseX, int mouseY) {
        // 检查是否在棋盘网格范围内
        if (mouseX < MARGIN - CELL_SIZE / 2 || mouseX > MARGIN + CELL_SIZE * (boardSize - 1) + CELL_SIZE / 2
                || mouseY < MARGIN - CELL_SIZE / 2 || mouseY > MARGIN + CELL_SIZE * (boardSize - 1) + CELL_SIZE / 2) {
            return;
        }

        // 计算最近的交叉点
        int col = Math.round((float) (mouseX - MARGIN) / CELL_SIZE);
        int row = Math.round((float) (mouseY - MARGIN) / CELL_SIZE);

        // 限制在有效范围内
        if (col < 0 || col >= boardSize || row < 0 || row >= boardSize) {
            return;
        }

        // 调用游戏逻辑落子
        String result = game.placePiece(row, col);
        // 重绘棋盘
        repaint();
        // 通知主窗口
        if (callback != null) {
            callback.onPiecePlaced(row, col, result);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // 开启抗锯齿，让线和圆更平滑
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制棋盘背景
        g2d.setColor(BOARD_COLOR);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // 绘制网格线
        drawGrid(g2d);

        // 绘制星位标记
        drawStarPoints(g2d);

        // 绘制坐标标注
        drawLabels(g2d);

        // 绘制棋子
        drawPieces(g2d);
    }

    /**
     * 绘制棋盘网格线
     */
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(LINE_COLOR);
        g2d.setStroke(new BasicStroke(1.0f));

        // 画横线和竖线
        for (int i = 0; i < boardSize; i++) {
            int pos = MARGIN + i * CELL_SIZE;
            // 横线
            g2d.drawLine(MARGIN, pos, MARGIN + CELL_SIZE * (boardSize - 1), pos);
            // 竖线
            g2d.drawLine(pos, MARGIN, pos, MARGIN + CELL_SIZE * (boardSize - 1));
        }
    }

    /**
     * 绘制星位标记（天元和四角星位）
     */
    private void drawStarPoints(Graphics2D g2d) {
        // 星位位置：天元(7,7)和四角(3,3)(3,11)(11,3)(11,11)
        int[][] starPositions = {
                {3, 3}, {3, 7}, {3, 11},
                {7, 3}, {7, 7}, {7, 11},
                {11, 3}, {11, 7}, {11, 11}
        };

        g2d.setColor(STAR_COLOR);
        int starRadius = 4; // 星位点半径

        for (int[] pos : starPositions) {
            int x = MARGIN + pos[1] * CELL_SIZE;
            int y = MARGIN + pos[0] * CELL_SIZE;
            g2d.fillOval(x - starRadius, y - starRadius, starRadius * 2, starRadius * 2);
        }
    }

    /**
     * 绘制坐标标注
     */
    private void drawLabels(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        // 用稍微大一点的字体
        g2d.setFont(new Font("宋体", Font.PLAIN, 12));

        // 列标注：A~O
        for (int i = 0; i < boardSize; i++) {
            String label = String.valueOf((char) ('A' + i));
            int x = MARGIN + i * CELL_SIZE;
            // 文字居中于交叉点
            java.awt.FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2d.drawString(label, x - labelWidth / 2, MARGIN - 10);
        }

        // 行标注：1~15
        for (int i = 0; i < boardSize; i++) {
            String label = String.valueOf(i + 1);
            int y = MARGIN + i * CELL_SIZE;
            java.awt.FontMetrics fm = g2d.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            int labelHeight = fm.getAscent();
            g2d.drawString(label, MARGIN - 5 - labelWidth, y + labelHeight / 4);
        }
    }

    /**
     * 绘制所有棋子
     */
    private void drawPieces(Graphics2D g2d) {
        int[][] board = game.getBoard();
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (board[i][j] != 0) {
                    drawPiece(g2d, i, j, board[i][j]);
                }
            }
        }
    }

    /**
     * 绘制单个棋子
     * @param g2d 绘图上下文
     * @param row 行
     * @param col 列
     * @param player 棋子类型：1=黑棋 2=白棋
     */
    private void drawPiece(Graphics2D g2d, int row, int col, int player) {
        int x = MARGIN + col * CELL_SIZE;
        int y = MARGIN + row * CELL_SIZE;
        int radius = CELL_SIZE / 2 - 2; // 棋子半径比格子的一半小一点，留点空隙

        // 黑子：黑色实心圆带高光效果
        // 白子：白色实心圆带黑色边框和高光效果
        if (player == 1) {
            // 黑棋
            // 如果需要阴影效果，可以画一个略偏移的深色圆
            // 主圆：黑色
            g2d.setColor(Color.BLACK);
            g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);

            // 高光效果：左上角画白色小弧形
            g2d.setColor(new Color(80, 80, 80));
            g2d.fillOval(x - radius + 5, y - radius + 5, radius / 2, radius / 2);

        } else {
            // 白棋
            // 黑色边框
            g2d.setColor(Color.BLACK);
            g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);

            // 白色内部
            g2d.setColor(Color.WHITE);
            g2d.fillOval(x - radius + 2, y - radius + 2, radius * 2 - 4, radius * 2 - 4);

            // 高光效果
            g2d.setColor(new Color(220, 220, 220));
            g2d.fillOval(x - radius + 6, y - radius + 6, radius / 3, radius / 3);
        }
    }
}
