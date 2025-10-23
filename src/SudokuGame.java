import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class SudokuGame extends JFrame {
    private final JButton[][] cells = new JButton[9][9];
    private final int[][] board = new int[9][9];
    private final int[][] solution = new int[9][9];
    private int selectedNumber = 0;
    private final Random random = new Random();

    private final List<JButton> numberButtons = new ArrayList<>();
    public SudokuGame() {
        setTitle("SUDOKU");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 700);
        setLayout(new BorderLayout(10, 10));

        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 2, 2));
        gridPanel.setBackground(Color.BLACK);

        for (int br = 0; br < 3; br++) { // Block Row
            for (int bc = 0; bc < 3; bc++) { // Block Column
                JPanel subGrid = new JPanel(new GridLayout(3, 3, 1, 1));
                subGrid.setBackground(Color.BLACK);

                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        int actualRow = br * 3 + r;
                        int actualCol = bc * 3 + c;
                        JButton cell = new JButton();
                        cell.setFont(new Font("Arial", Font.BOLD, 20));
                        cell.setFocusPainted(false);
                        cell.setBackground(Color.WHITE);
                        cell.setBorder(null);
                        cell.addActionListener(e -> {
                            if (cell.isEnabled()) {
                                cell.setBackground(Color.WHITE);
                            }
                            if (selectedNumber != 0 && cell.isEnabled()) {
                                cell.setText(String.valueOf(selectedNumber));
                            } else if (selectedNumber == 0 && cell.isEnabled()) {
                                cell.setText("");
                            }
                        });
                        cells[actualRow][actualCol] = cell;
                        subGrid.add(cell);
                    }
                }
                gridPanel.add(subGrid);
            }
        }
        JPanel numberControlPanel = new JPanel(new GridLayout(1, 0, 5, 5));
        numberControlPanel.setBackground(Color.DARK_GRAY);
        numberControlPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5)); // Padding

        for (int i = 1; i <= 9; i++) {
            JButton numberBtn = new JButton(String.valueOf(i));
            numberBtn.setBackground(Color.BLACK);
            numberBtn.setForeground(Color.WHITE);
            numberBtn.setFont(new Font("Arial", Font.BOLD, 20));
            int num = i;
            numberBtn.addActionListener(e -> {
                selectedNumber = num;
                for (JButton btn : numberButtons) {
                    btn.setBackground(Color.BLACK);
                }
                numberBtn.setBackground(Color.BLUE);
            });
            numberButtons.add(numberBtn);
            numberControlPanel.add(numberBtn);
        }

        JButton clearBtn = new JButton("X");
        clearBtn.setBackground(Color.BLACK);
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("Arial", Font.BOLD, 20));
        clearBtn.addActionListener(e -> {
            selectedNumber = 0;
            for (JButton btn : numberButtons) {
                btn.setBackground(Color.BLACK);
            }
            clearBtn.setBackground(Color.BLUE);
        });
        numberButtons.add(clearBtn);
        numberControlPanel.add(clearBtn);

        JPanel actionControlPanel = new JPanel(new GridLayout(1, 0, 5, 5));
        actionControlPanel.setBackground(Color.DARK_GRAY);
        actionControlPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); // Padding

        JButton resetBtn = new JButton("RESET");
        resetBtn.setBackground(Color.BLUE);
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFont(new Font("Arial", Font.BOLD, 16));
        resetBtn.addActionListener(e -> loadBoard(board));

        JButton exitBtn = new JButton("EXIT");
        exitBtn.setBackground(Color.RED);
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        exitBtn.addActionListener(e -> System.exit(0));

        JButton solveBtn = new JButton("SOLUTION");
        solveBtn.setBackground(Color.YELLOW);
        solveBtn.setFont(new Font("Arial", Font.BOLD, 16));
        solveBtn.addActionListener(e -> loadBoard(solution));

        JButton checkBtn = new JButton("CHECK");
        checkBtn.setBackground(Color.GREEN);
        checkBtn.setFont(new Font("Arial", Font.BOLD, 16));
        checkBtn.addActionListener(e -> checkMoves());

        JButton newPuzzleBtn = new JButton("NEW");
        newPuzzleBtn.setBackground(new Color(128, 0, 128));
        newPuzzleBtn.setForeground(Color.WHITE);
        newPuzzleBtn.setFont(new Font("Arial", Font.BOLD, 16));
        newPuzzleBtn.addActionListener(e -> generateNewPuzzle());

        actionControlPanel.add(resetBtn);
        actionControlPanel.add(exitBtn);
        actionControlPanel.add(solveBtn);
        actionControlPanel.add(checkBtn);
        actionControlPanel.add(newPuzzleBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.DARK_GRAY);
        southPanel.add(numberControlPanel, BorderLayout.NORTH);
        southPanel.add(actionControlPanel, BorderLayout.SOUTH);

        add(gridPanel, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        generateNewPuzzle();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void generateNewPuzzle() {
        int[][] fullBoard = new int[9][9];
        fillBoard(fullBoard);
        copyBoard(fullBoard, solution);
        removeNumbers(fullBoard);
        copyBoard(fullBoard, board);
        loadBoard(board);
    }

    private boolean fillBoard(int[][] grid) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (grid[row][col] == 0) {
                    List<Integer> nums = new ArrayList<>();
                    for (int i = 1; i <= 9; i++) nums.add(i);
                    Collections.shuffle(nums);
                    for (int num : nums) {
                        if (isValid(grid, row, col, num)) {
                            grid[row][col] = num;
                            if (fillBoard(grid)) return true;
                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }
    private void removeNumbers(int[][] grid) {
        int cellsToRemove = 40 + random.nextInt(20);
        while (cellsToRemove > 0) {
            int r = random.nextInt(9);
            int c = random.nextInt(9);
            if (grid[r][c] != 0) {
                grid[r][c] = 0;
                cellsToRemove--;
            }
        }
    }
    private boolean isValid(int[][] grid, int row, int col, int num) {
        for (int i = 0; i < 9; i++)
            if (grid[row][i] == num || grid[i][col] == num)
                return false;

        int boxRow = row - row % 3, boxCol = col - col % 3;
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (grid[boxRow + r][boxCol + c] == num)
                    return false;

        return true;
    }
    private void loadBoard(int[][] grid) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JButton cell = cells[r][c];
                int val = grid[r][c];
                if (val == 0) {
                    cell.setText("");
                    cell.setEnabled(true);
                    cell.setBackground(Color.WHITE);
                } else {
                    cell.setText(String.valueOf(val));
                    cell.setEnabled(false);
                    cell.setBackground(new Color(230, 230, 230));
                }
            }
        }
    }
    private void copyBoard(int[][] src, int[][] dest) {
        for (int r = 0; r < 9; r++)
            System.arraycopy(src[r], 0, dest[r], 0, 9);
    }
    private void checkMoves() {
        boolean isFull = true;
        boolean isCorrect = true;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                JButton cell = cells[r][c];
                String text = cell.getText();
                if (text.isEmpty()) {
                    isFull = false;
                    if(cell.isEnabled()) {
                        cell.setBackground(Color.WHITE);
                    }
                }
                else if (cell.isEnabled()) {
                    int val = Integer.parseInt(text);
                    if (val != solution[r][c]) {
                        isCorrect = false;
                        cell.setBackground(Color.RED);
                    } else {
                        cell.setBackground(Color.GREEN);
                    }
                }
            }
        }
        if (isFull && isCorrect) {
            JOptionPane.showMessageDialog(this, "Congratulations, You Won!", "Sudoku", JOptionPane.INFORMATION_MESSAGE);
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    cells[r][c].setEnabled(false);
                }
            }
        } else if (isFull) {
            JOptionPane.showMessageDialog(this, "The board is full, but something is incorrect.", "Check Again", JOptionPane.WARNING_MESSAGE);
        }
    }
    static void main() {
        SwingUtilities.invokeLater(SudokuGame::new);
    }
}