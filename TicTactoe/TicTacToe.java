import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class TicTacToe extends JFrame {
    private char[][] board = new char[3][3];
    private JButton[][] buttons = new JButton[3][3];
    private JLabel statusLabel = new JLabel("Game Ready", SwingConstants.CENTER);

    private boolean isGameOver = false;
    private boolean vsAI = true;
    private boolean xTurn = true;
    private int difficulty = 1;

    public TicTacToe() {
        setTitle("Tic-Tac-Toe");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel grid = new JPanel(new GridLayout(3, 3, 15, 15));
        grid.setBorder(BorderFactory.createEmptyBorder(60, 100, 60, 100));

        Font font = new Font("Segoe UI", Font.BOLD, 100);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = '-';

                buttons[i][j] = new JButton("");
                buttons[i][j].setFont(font);

                final int r = i, c = j;
                buttons[i][j].addActionListener(e -> playMove(r, c));

                grid.add(buttons[i][j]);
            }
        }

        add(grid, BorderLayout.CENTER);

        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        add(statusLabel, BorderLayout.NORTH);

        JButton restart = new JButton("NEW GAME");
        restart.addActionListener(e -> startSelection());
        add(restart, BorderLayout.SOUTH);

        setVisible(true);
        startSelection();
    }

    private void startSelection() {
        resetBoard();

        String[] modes = {"PvP", "PvAI"};
        int m = JOptionPane.showOptionDialog(this, "Select Mode", "Menu", 0, 3, null, modes, modes[0]);
        vsAI = (m == 1);

        if (vsAI) {
            String[] diffs = {"Easy", "Hard"};
            difficulty = JOptionPane.showOptionDialog(this, "Difficulty", "AI", 0, 3, null, diffs, diffs[1]);
        }

        xTurn = true;
        statusLabel.setText("Player X Turn");
    }

    private void playMove(int r, int c) {
        if (board[r][c] != '-' || isGameOver) return;

        updateSquare(r, c, xTurn ? 'X' : 'O');

        if (checkWin()) return;

        xTurn = !xTurn;
        statusLabel.setText(xTurn ? "Player X Turn" : "Player O Turn");

        if (vsAI && !xTurn) makeAIMove();
    }

    private void makeAIMove() {
        int r = -1, c = -1;

        if (difficulty == 0) {
            int[] move = randomMove();
            r = move[0]; c = move[1];
        } else {
            int[] move = minimax(board, 'O');
            r = move[1]; c = move[2];

            if (r == -1) {
                int[] fallback = randomMove();
                r = fallback[0]; c = fallback[1];
            }
        }

        updateSquare(r, c, 'O');

        if (!checkWin()) {
            xTurn = true;
            statusLabel.setText("Player X Turn");
        }
    }

    private int[] randomMove() {
        Random rand = new Random();
        while (true) {
            int r = rand.nextInt(3);
            int c = rand.nextInt(3);
            if (board[r][c] == '-') return new int[]{r, c};
        }
    }

    private void updateSquare(int r, int c, char p) {
        board[r][c] = p;
        buttons[r][c].setText(String.valueOf(p));
        buttons[r][c].setEnabled(false);
    }

    private boolean checkWin() {
        char w = getWinner(board);

        if (w != ' ' || isFull(board)) {
            isGameOver = true;
            String res = (w == ' ') ? "Draw!" : "Player " + w + " Wins!";
            statusLabel.setText(res);
            JOptionPane.showMessageDialog(this, res);
            return true;
        }
        return false;
    }

    private char getWinner(char[][] b) {
        for (int i = 0; i < 3; i++) {
            if (b[i][0] != '-' && b[i][0] == b[i][1] && b[i][1] == b[i][2]) return b[i][0];
            if (b[0][i] != '-' && b[0][i] == b[1][i] && b[1][i] == b[2][i]) return b[0][i];
        }

        if (b[0][0] != '-' && b[0][0] == b[1][1] && b[1][1] == b[2][2]) return b[0][0];
        if (b[0][2] != '-' && b[0][2] == b[1][1] && b[1][1] == b[2][0]) return b[0][2];

        return ' ';
    }

    private boolean isFull(char[][] b) {
        for (char[] row : b)
            for (char c : row)
                if (c == '-') return false;
        return true;
    }

    private void resetBoard() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                board[i][j] = '-';
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
            }

        isGameOver = false;
        xTurn = true;
        statusLabel.setText("Player X Turn");
    }

    private int[] minimax(char[][] b, char p) {
        char win = getWinner(b);

        if (win == 'O') return new int[]{1, -1, -1};
        if (win == 'X') return new int[]{-1, -1, -1};
        if (isFull(b)) return new int[]{0, -1, -1};

        int best = (p == 'O') ? -2 : 2;
        int br = -1, bc = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (b[i][j] == '-') {
                    b[i][j] = p;

                    int score = minimax(b, (p == 'O') ? 'X' : 'O')[0];

                    b[i][j] = '-';

                    if ((p == 'O' && score > best) || (p == 'X' && score < best)) {
                        best = score;
                        br = i;
                        bc = j;
                    }
                }
            }
        }

        return new int[]{best, br, bc};
    }

    public static void main(String[] args) {
        new TicTacToe();
    }
}