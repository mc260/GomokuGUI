package gomokugui;

import java.util.ArrayList;
import java.util.List;

/**
 * 五子棋游戏核心类（GUI版本）
 * 封装棋盘状态、游戏流程、胜负判断、悔棋、历史记录等全部逻辑
 * 不含任何控制台输入输出，通过方法返回值与GUI层交互
 */
public class GomokuGameGUI {
    // 棋盘大小：标准五子棋 15×15
    public static final int SIZE = 15;
    // 棋盘二维数组：0=空位 1=黑棋 2=白棋
    private int[][] board;
    // 最近五局历史记录，内存存储，程序退出即清空
    private List<String> history;
    // 双方剩余悔棋次数：下标0=黑方 下标1=白方，初始各1次
    private int[] undoLeft;
    // 是否正在游戏中（游戏未结束）
    private boolean playing;
    // 是否暂停
    private boolean paused;

    // 当前落子玩家：1=黑 2=白，黑方先行
    private int currentPlayer;
    // 上一步落子坐标，专门用于悔棋，避免遍历找子的逻辑漏洞
    private int lastMoveRow;
    private int lastMoveCol;
    // 上一步落子之前棋盘的样子，用于悔棋恢复
    private int lastCurrentPlayer;
    // 游戏是否结束的标记
    private boolean gameOver;
    // 赢家标记：1=黑胜 2=白胜 0=平局 -1=未结束
    private int winner;
    // 本局总步数
    private int stepCount;
    // 上局赢家（用于GUI显示"上一局赢家"）
    private String lastWinner;

    /**
     * 构造方法：初始化所有游戏状态
     */
    public GomokuGameGUI() {
        board = new int[SIZE][SIZE];
        history = new ArrayList<>();
        undoLeft = new int[2];
        lastWinner = "无";
        resetGame();
    }

    /**
     * 重置单局游戏状态
     * 棋盘、玩家、步数、悔棋次数全部恢复初始值，历史记录保留
     */
    public void resetGame() {
        // 初始化棋盘为全空位
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = 0;
            }
        }
        // 重置玩家：黑方先行
        currentPlayer = 1;
        // 重置上一步落子坐标
        lastMoveRow = -1;
        lastMoveCol = -1;
        lastCurrentPlayer = -1;
        // 重置游戏状态
        gameOver = false;
        winner = -1;
        paused = false;
        playing = true;
        // 重置步数
        stepCount = 0;
        // 重置双方悔棋次数为各1次
        undoLeft[0] = 1;
        undoLeft[1] = 1;
    }

    /**
     * 在指定位置落子
     * @param row 行号（0~14）
     * @param col 列号（0~14）
     * @return 落子结果："ok"=成功 "occupied"=位置已有棋子 "gameover"=游戏已结束 "paused"=游戏已暂停 "invalid"=坐标非法
     */
    public String placePiece(int row, int col) {
        // 检查是否可以落子
        if (gameOver) {
            return "gameover";
        }
        if (paused) {
            return "paused";
        }
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            return "invalid";
        }
        if (board[row][col] != 0) {
            return "occupied";
        }

        // 记录落子前的状态，用于悔棋
        lastMoveRow = row;
        lastMoveCol = col;
        lastCurrentPlayer = currentPlayer;

        // 正式落子
        board[row][col] = currentPlayer;
        stepCount++;

        // 落子后判断胜负/平局
        if (checkWin(row, col, currentPlayer)) {
            gameOver = true;
            winner = currentPlayer;
            playing = false;
            // 记录并更新历史
            lastWinner = (winner == 1) ? "黑棋" : "白棋";
            recordResult();
            return "win";
        } else if (isBoardFull()) {
            gameOver = true;
            winner = 0;
            playing = false;
            lastWinner = "平局";
            recordResult();
            return "draw";
        } else {
            // 切换到对方回合
            currentPlayer = (currentPlayer == 1) ? 2 : 1;
            return "ok";
        }
    }

    /**
     * 胜负判断核心
     * 以当前落子点为中心，检查横竖斜四个方向是否连成五子
     * 只判断落子点周围，比遍历整个棋盘高效很多
     */
    private boolean checkWin(int row, int col, int piece) {
        // 四个方向：竖、横、右下斜、左下斜
        int[][] dirs = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

        for (int[] dir : dirs) {
            int count = 1; // 当前落子本身算 1 颗
            // 正向统计连续同色棋子
            count += countInDirection(row, col, dir[0], dir[1], piece);
            // 反向统计连续同色棋子
            count += countInDirection(row, col, -dir[0], -dir[1], piece);

            // 任意方向达到 5 颗即获胜
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    // 向指定方向统计连续同色棋子的数量
    private int countInDirection(int row, int col, int dr, int dc, int piece) {
        int count = 0;
        int r = row + dr;
        int c = col + dc;

        // 不越界且棋子颜色相同就继续计数
        while (r >= 0 && r < SIZE && c >= 0 && c < SIZE && board[r][c] == piece) {
            count++;
            r += dr;
            c += dc;
        }
        return count;
    }

    // 判断棋盘是否已下满（无空位）
    private boolean isBoardFull() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 处理悔棋逻辑
     * 1. 校验是否满足悔棋条件（有步数、有剩余次数）
     * 2. 直接使用记录好的上一步坐标清空棋子
     * 3. 恢复步数、回合、游戏状态
     * @return 悔棋是否成功
     */
    public boolean undo() {
        // 还没下过棋，不能悔
        if (stepCount == 0 || lastMoveRow == -1) {
            return false;
        }
        // 游戏结束后不能悔棋
        if (gameOver) {
            return false;
        }
        // 上一步玩家悔棋次数用完
        int lastPlayerIndex = (lastCurrentPlayer == 1) ? 0 : 1;
        if (undoLeft[lastPlayerIndex] <= 0) {
            return false;
        }

        // 直接撤销上一步落子，无需遍历棋盘
        board[lastMoveRow][lastMoveCol] = 0;
        stepCount--;
        undoLeft[lastPlayerIndex]--;   // 扣除悔棋次数
        currentPlayer = lastCurrentPlayer; // 回合还给上一步玩家

        // 清空上一步记录，避免重复悔棋
        lastMoveRow = -1;
        lastMoveCol = -1;

        return true;
    }

    /**
     * 认输：当前玩家认输，对方直接获胜
     */
    public String giveUp() {
        if (gameOver) {
            return "游戏已经结束";
        }
        gameOver = true;
        playing = false;
        // 对方获胜
        winner = (currentPlayer == 1) ? 2 : 1;
        lastWinner = (winner == 1) ? "黑棋" : "白棋";
        // 记录由当前玩家认输导致的结果
        recordResult();
        return "ok";
    }

    // 记录本局结果，最多保留最近 5 局
    private void recordResult() {
        String result;
        if (winner == 0) {
            result = "平局";
        } else {
            result = (winner == 1) ? "黑棋胜" : "白棋胜";
        }

        history.add("第" + (history.size() + 1) + "局：" + result + "，步数：" + stepCount);
        // 超出 5 条则删除最早的一条
        if (history.size() > 5) {
            history.remove(0);
        }
    }

    /**
     * 获取最近五局历史记录（返回副本）
     */
    public String[] getHistory() {
        return history.toArray(new String[0]);
    }

    // ========== Getter 方法 ==========

    /** 获取棋盘数据 */
    public int[][] getBoard() {
        return board;
    }

    /** 获取棋盘大小 */
    public int getSize() {
        return SIZE;
    }

    /** 获取当前玩家：1=黑 2=白 */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /** 当前玩家名称 */
    public String getCurrentPlayerName() {
        return (currentPlayer == 1) ? "黑棋" : "白棋";
    }

    /** 游戏是否已结束 */
    public boolean isGameOver() {
        return gameOver;
    }

    /** 是否正在游戏中 */
    public boolean isPlaying() {
        return playing;
    }

    /** 是否已暂停 */
    public boolean isPaused() {
        return paused;
    }

    /** 获取赢家：1=黑胜 2=白胜 0=平局 -1=未结束 */
    public int getWinner() {
        return winner;
    }

    /** 获取赢家名称 */
    public String getWinnerName() {
        if (winner == 1) return "黑棋";
        if (winner == 2) return "白棋";
        if (winner == 0) return "平局";
        return "未结束";
    }

    /** 获取步数 */
    public int getStepCount() {
        return stepCount;
    }

    /** 获取黑方剩余悔棋次数 */
    public int getBlackUndoLeft() {
        return undoLeft[0];
    }

    /** 获取白方剩余悔棋次数 */
    public int getWhiteUndoLeft() {
        return undoLeft[1];
    }

    /** 获取上局赢家 */
    public String getLastWinner() {
        return lastWinner;
    }

    // ========== 游戏控制方法 ==========

    /** 设置暂停状态 */
    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    /** 强制结束游戏 */
    public void forceEnd() {
        gameOver = true;
        playing = false;
        paused = false;
    }
}
