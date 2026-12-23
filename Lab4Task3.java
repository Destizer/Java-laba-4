import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Lab4Task3 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Lab4Task3::createWindow);
    }

    private static void createWindow() {
        JFrame frame = new JFrame("Крестики-нолики");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new GamePanel());
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static class GamePanel extends JPanel {
        // Клетки пронумерованы слева направо и сверху вниз.
        private static final int[][] WINNING_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
        };
        private static final Color CELL_COLOR = new Color(237, 243, 251);
        private static final Color WIN_COLOR = new Color(151, 221, 175);
        private final JButton[] cells = new JButton[9];
        private final JLabel status = new JLabel("", SwingConstants.CENTER);
        private char currentPlayer;
        private int moves;

        GamePanel() {
            super(new BorderLayout(0, 12));
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            status.setFont(status.getFont().deriveFont(Font.BOLD, 20f));
            add(status, BorderLayout.NORTH);

            JPanel board = new JPanel(new GridLayout(3, 3, 6, 6));
            board.setPreferredSize(new Dimension(330, 330));
            for (int i = 0; i < cells.length; i++) {
                JButton cell = new JButton();
                cell.setFont(cell.getFont().deriveFont(Font.BOLD, 52f));
                cell.setContentAreaFilled(false);
                cell.setOpaque(true);
                cell.addActionListener(event -> play(cell));
                cells[i] = cell;
                board.add(cell);
            }
            add(board, BorderLayout.CENTER);

            JButton newGame = new JButton("Новая игра");
            newGame.addActionListener(event -> resetGame());
            add(newGame, BorderLayout.SOUTH);
            resetGame();
        }

        private void play(JButton cell) {
            String mark = String.valueOf(currentPlayer);
            cell.setText(mark);
            cell.setEnabled(false);
            moves++;

            int[] winningLine = findWinningLine(mark);
            if (winningLine != null) {
                for (int index : winningLine) {
                    cells[index].setBackground(WIN_COLOR);
                }
                for (JButton button : cells) {
                    button.setEnabled(false);
                }
                status.setText("Победил " + currentPlayer + "!");
            } else if (moves == cells.length) {
                status.setText("Ничья!");
            } else {
                currentPlayer = currentPlayer == 'X' ? 'O' : 'X';
                status.setText("Ход: " + currentPlayer);
            }
        }

        private int[] findWinningLine(String mark) {
            for (int[] line : WINNING_LINES) {
                if (mark.equals(cells[line[0]].getText())
                        && mark.equals(cells[line[1]].getText())
                        && mark.equals(cells[line[2]].getText())) {
                    return line;
                }
            }
            return null;
        }

        private void resetGame() {
            currentPlayer = 'X';
            moves = 0;
            for (JButton cell : cells) {
                cell.setText("");
                cell.setBackground(CELL_COLOR);
                cell.setEnabled(true);
            }
            status.setText("Ход: " + currentPlayer);
        }
    }
}
