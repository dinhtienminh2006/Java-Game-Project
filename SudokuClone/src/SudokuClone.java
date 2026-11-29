import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SudokuClone {
    class Tile extends JButton {
        int rowNum;
        int colNum;
        Tile(int rowNum, int colNum){
            this.rowNum = rowNum;
            this.colNum = colNum;
        }
    }

    int windowWidth = 600;
    int windowHeight = 660;

    // Color Palette
    Color backgroundHeader = new Color(44, 62, 80);         // Dark navy header
    Color bgGivenTile = new Color(214, 234, 248);   // Soft sky blue
    Color bgEmptyTile = new Color(253, 254, 254);   // Crisp off-white
    Color bgHintTile = new Color(213, 245, 227);    // Soft mint green
    Color bgCorrectTile = new Color(235, 245, 251); // Light ice blue
    Color bgNumButton = new Color(52, 73, 94);         // Slate blue
    Color bgNumSelected = new Color(46, 204, 113);  // Emerald green
    Color bgHintButton = new Color(241, 196, 15);      // Warm gold

    String[][] puzzles = {
        // Puzzle 1
        {
            "--74916-5",
            "2---6-3-9",
            "-----7-1-",
            "-586----4",
            "--3----9-",
            "--62--187",
            "9-4-7---2",
            "67-83----",
            "81--45---"
        },
        // Puzzle 2
        {
            "53--7----",
            "6--195---",
            "-98----6-",
            "8---6---3",
            "4--8-3--1",
            "7---2---6",
            "-6----28-",
            "---419--5",
            "----8--79"
        },
        // Puzzle 3
        {
            "--9748---",
            "7--------",
            "-2-1-9---",
            "--7---24-",
            "-64-1-59-",
            "-98---3--",
            "---8-3-2-",
            "--------6",
            "---2759--"
        }
    };

    String[][] solutions = {
        // Solution 1
        {
            "387491625",
            "241568379",
            "569327418",
            "758619234",
            "123784596",
            "496253187",
            "934176852",
            "675832941",
            "812945763"
        },
        // Solution 2
        {
            "534678912",
            "672195348",
            "198342567",
            "859761423",
            "426853791",
            "713924856",
            "961537284",
            "287419635",
            "345286179"
        },
        // Solution 3
        {
            "519748632",
            "783652419",
            "426139875",
            "357986241",
            "264317598",
            "198524367",
            "975863124",
            "832491756",
            "641275983"
        }
    };

    String[] puzzle;
    String[] solution;
    int lastPuzzleIndex = -1;
    Random random = new Random();

    Tile[][] boardTiles = new Tile[9][9];

    JFrame frame = new JFrame("Sudoku");
    JLabel textLabel = new JLabel();
    JButton hintButton = new JButton();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JPanel buttonsPanel = new JPanel();

    JButton numSelected = null;
    int errors = 0;
    int hintsRemaining = 3;

    // Constructor
    SudokuClone(){
        frame.setSize(windowWidth, windowHeight);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Top Bar Setup (Score on Left/Center, Hint Button on Right)
        textPanel.setLayout(new BorderLayout());
        textPanel.setBackground(backgroundHeader);
        textPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        textLabel.setFont(new Font("Arial", Font.BOLD, 28));
        textLabel.setForeground(Color.WHITE);
        textLabel.setHorizontalAlignment(JLabel.LEFT);
        textLabel.setText("Sudoku Errors: 0");
        textPanel.add(textLabel, BorderLayout.WEST);

        hintButton.setFont(new Font("Arial", Font.BOLD, 18));
        hintButton.setText("Hint (3)");
        hintButton.setBackground(bgHintButton);
        hintButton.setForeground(new Color(44, 62, 80));
        hintButton.setFocusable(false);
        hintButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        hintButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                useHint();
            }
        });
        textPanel.add(hintButton, BorderLayout.EAST);

        frame.add(textPanel, BorderLayout.NORTH);

        //Choose random level to start
        selectRandomPuzzle();

        boardPanel.setLayout(new GridLayout(9, 9));
        setupTiles();
        frame.add(boardPanel, BorderLayout.CENTER);

        buttonsPanel.setLayout(new GridLayout(1, 9));
        setupButtons();
        frame.add(buttonsPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    void selectRandomPuzzle() {
        int newIndex = random.nextInt(puzzles.length);
        while (puzzles.length > 1 && newIndex == lastPuzzleIndex) {
            newIndex = random.nextInt(puzzles.length);
        }
        lastPuzzleIndex = newIndex;
        puzzle = puzzles[newIndex];
        solution = solutions[newIndex];
    }

    // Reveals 1 random empty cell with its correct solution
    void useHint() {
        if (hintsRemaining <= 0) {
            return;
        }

        // Gather all currently empty tiles
        ArrayList<Tile> emptyTiles = new ArrayList<>();
        for (int rowNum = 0; rowNum < 9; rowNum++) {
            for (int colNum = 0; colNum < 9; colNum++) {
                if (boardTiles[rowNum][colNum].getText().isEmpty()) {
                    emptyTiles.add(boardTiles[rowNum][colNum]);
                }
            }
        }

        if (emptyTiles.isEmpty()) {
            return;
        }

        // Pick one random empty tile and fill its answer
        Tile chosenTile = emptyTiles.get(random.nextInt(emptyTiles.size()));
        String correctNum = String.valueOf(solution[chosenTile.rowNum].charAt(chosenTile.colNum));
        chosenTile.setText(correctNum);
        chosenTile.setFont(new Font("Arial", Font.BOLD, 20));
        chosenTile.setBackground(bgHintTile);
        chosenTile.setForeground(new Color(30, 132, 73));

        // Update hint count and button state
        hintsRemaining--;
        hintButton.setText("Hint (" + hintsRemaining + ")");
        if (hintsRemaining == 0) {
            hintButton.setEnabled(false);
            hintButton.setBackground(Color.LIGHT_GRAY);
        }

        // Check if that hint completed the board
        checkWin();
    }

    // Checks if the user win or not
    void checkWin() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (boardTiles[r][c].getText().isEmpty()) {
                    return; // Still at least one empty cell
                }
            }
        }

        int choice = JOptionPane.showConfirmDialog(
            frame,
            "Congratulations, you solved it! Play another puzzle?",
            "You Win!",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            resetGame();
        } else {
            System.exit(0);
        }
    }

    //Reset a game to a completely new
    void resetGame() {
        errors = 0;
        textLabel.setText("Sudoku Errors: 0");

        hintsRemaining = 3;
        hintButton.setText("Hint: 3");
        hintButton.setEnabled(true);
        hintButton.setBackground(bgHintButton);

        if (numSelected != null) {
            numSelected.setBackground(bgNumButton);
            numSelected = null;
        }

        selectRandomPuzzle();
        boardPanel.removeAll();
        setupTiles();
        boardPanel.revalidate();
        boardPanel.repaint();
    }


    //set up board game function
    void setupTiles(){
        for (int rowNum = 0; rowNum < 9; rowNum++){
            for (int colNum = 0; colNum < 9; colNum++){
                Tile tile = new Tile(rowNum, colNum);
                boardTiles[rowNum][colNum] = tile;

                char tileChar = puzzle[rowNum].charAt(colNum);
                if (tileChar != '-'){
                    tile.setFont(new Font("Arial", Font.BOLD, 20));
                    tile.setText(String.valueOf(tileChar));
                    tile.setBackground(bgGivenTile);
                    tile.setForeground(new Color(27, 79, 114));
                } else {
                    tile.setFont(new Font("Arial", Font.PLAIN, 20));
                    tile.setBackground(bgEmptyTile);
                    tile.setForeground(new Color(44, 62, 80));
                }

                if ((rowNum == 2 && colNum == 2) || (rowNum == 2 && colNum == 5) || (rowNum == 5 && colNum == 2) || (rowNum == 5 && colNum == 5)){
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 5, 5, Color.black));
                } else if (rowNum == 2 || rowNum == 5){
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 5, 1, Color.black)); //Bottom border
                } else if (colNum == 2 || colNum == 5){
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 5, Color.black)); //Right border
                } else {
                    tile.setBorder(BorderFactory.createLineBorder(Color.black));
                }

                tile.setFocusable(false);
                boardPanel.add(tile);

                tile.addActionListener(new ActionListener(){
                    public void actionPerformed(ActionEvent e){
                        Tile tile = (Tile) e.getSource();
                        int rowNum = tile.rowNum;
                        int colNum = tile.colNum;
                        if (numSelected != null){
                            if (!tile.getText().isEmpty()){
                                return;
                            }
                            String numSelectedText = numSelected.getText();
                            String tileSolution = String.valueOf(solution[rowNum].charAt(colNum));
                            if (tileSolution.equals(numSelectedText)){
                                tile.setText(numSelectedText);
                                tile.setFont(new Font("Arial", Font.BOLD, 20));
                                tile.setBackground(bgCorrectTile);
                                checkWin(); // Check if this was the last tile needed to win
                            } else {
                                errors += 1;
                                textLabel.setText("Sudoku Errors: " + errors);

                                if (errors > 10) {
                                    int choice = JOptionPane.showConfirmDialog(
                                        frame,
                                        "You lose! Want to try again?",
                                        "Game Over",
                                        JOptionPane.YES_NO_OPTION
                                    );

                                    if (choice == JOptionPane.YES_OPTION) {
                                        resetGame();
                                    } else {
                                        System.exit(0);
                                    }
                                }
                            }
                        }
                    }
                });
            }
        }
    }

    void setupButtons() {
        for (int i = 1; i < 10; i++){
            JButton button = new JButton();
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.setText(String.valueOf(i));
            button.setFocusable(false);
            button.setBackground(bgNumButton);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(backgroundHeader, 1));
            buttonsPanel.add(button);

            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e){
                    JButton button = (JButton) e.getSource();
                    if (numSelected != null){
                        numSelected.setBackground(bgNumButton);
                    }
                    numSelected = button;
                    numSelected.setBackground(bgNumSelected);
                }
            });
        }
    }

}

//Inspired and thanks to the instruction of Kenny Yip Coding YTB. <3