/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.hedgeyourbet;

/**
 *
 * @author 23034751
 */
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class HedgeYourBetUsingFile extends JFrame {

    // ----- Visual constants (matched to the supplied design) -----
    private static final Color BG_COLOR = new Color(0xF5, 0xF7, 0xFC);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color HEADER_COLOR = new Color(0x11, 0x2E, 0x63);
    private static final Color BUTTON_COLOR = new Color(0x22, 0x3D, 0xD1);
    private static final Color SCORE_BG = new Color(0xFF, 0xD8, 0x7A);
    private static final Color SCORE_BORDER = new Color(0xE0, 0xB0, 0x3C);
    private static final Color PREV_SCORE_BG = new Color(0xDD, 0xE6, 0xFF);
    private static final Color PREV_SCORE_BORDER = new Color(0x9C, 0xB2, 0xF0);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    private static final Font QUESTION_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font OPTION_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);


    private static final String SCORE_FILE = "score.txt";


    private static final String[] CHOICES = {"Audi", "Mercedes Benz", "BMW"};

    private static final String[] QUESTIONS = {
        "What is the car which has the most technological features?",
        "Which car brand is famous for the 'Quattro' all-wheel-drive system?",
        "Which car brand's logo is a three-pointed star?",
        "Which car brand uses the slogan 'The Ultimate Driving Machine'?",
        "Which car brand was founded in Ingolstadt, Germany?"
    };

    // Index into CHOICES for the correct answer of each question
    // (0 = Audi, 1 = Mercedes Benz, 2 = BMW)
    private static final int[] CORRECT_INDEX = {1, 0, 1, 2, 0};

    // ----- Game state -----
    private int currentQuestion = 0;
    private int score = 0;
    private int previousScore = 0;

    // ----- UI components -----
    private JLabel topicLabel;
    private JCheckBox[] checkBoxes;
    private JButton submitButton;
    private JLabel scoreLabel;
    private JLabel previousScoreLabel;

    public HedgeYourBetUsingFile() {
        super("Hedge Your Bet");
        previousScore = loadPreviousScore();
        buildUI();
        showQuestion();
    }

    // ---------- File handling ----------

    private int loadPreviousScore() {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null && !line.trim().isEmpty()) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            // If the file is missing or corrupt, fall back to 0.
        }
        return 0;
    }

    /** Writes the current score to SCORE_FILE so it becomes the
     *  "previous score" the next time the game is launched. */
    private void saveScore(int finalScore) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORE_FILE))) {
            writer.println(finalScore);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not save your score to " + SCORE_FILE + ".",
                    "File error", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------- UI ----------

    private void buildUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new GridBagLayout());
        setSize(620, 760);
        setLocationRelativeTo(null);

        JPanel card = new JPanel();
        card.setBackground(CARD_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 30, 30, 30));
        card.setPreferredSize(new Dimension(460, 640));

        // Header (topic + question), dark navy background
        JPanel header = new JPanel();
        header.setBackground(HEADER_COLOR);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel topicTitle = new JLabel("Topic:");
        topicTitle.setForeground(Color.WHITE);
        topicTitle.setFont(TITLE_FONT);
        topicTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        topicLabel = new JLabel("", SwingConstants.CENTER);
        topicLabel.setForeground(Color.WHITE);
        topicLabel.setFont(QUESTION_FONT);
        topicLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        topicLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        header.add(topicTitle);
        header.add(topicLabel);
        header.setMaximumSize(new Dimension(400, 100));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(header);
        card.add(Box.createVerticalStrut(16));

        // Previous score banner (this is what part b adds)
        previousScoreLabel = new JLabel("Previous Score:  " + previousScore);
        previousScoreLabel.setOpaque(true);
        previousScoreLabel.setBackground(PREV_SCORE_BG);
        previousScoreLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PREV_SCORE_BORDER),
                new EmptyBorder(6, 12, 6, 12)));
        previousScoreLabel.setFont(OPTION_FONT);
        previousScoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        previousScoreLabel.setMaximumSize(new Dimension(220, 30));
        card.add(previousScoreLabel);
        card.add(Box.createVerticalStrut(20));

        // Checkboxes
        checkBoxes = new JCheckBox[CHOICES.length];
        for (int i = 0; i < CHOICES.length; i++) {
            JCheckBox cb = new JCheckBox(CHOICES[i]);
            cb.setFont(OPTION_FONT);
            cb.setBackground(CARD_COLOR);
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkBoxes[i] = cb;
            card.add(cb);
            card.add(Box.createVerticalStrut(20));
        }

        card.add(Box.createVerticalStrut(20));

        // Submit button
        submitButton = new JButton("Submit Answer");
        submitButton.setFont(BUTTON_FONT);
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(BUTTON_COLOR);
        submitButton.setFocusPainted(false);
        submitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitButton.setMaximumSize(new Dimension(160, 36));
        submitButton.addActionListener(new SubmitListener());
        card.add(submitButton);
        card.add(Box.createVerticalStrut(10));

        // Current score label
        scoreLabel = new JLabel("Score:  0");
        scoreLabel.setOpaque(true);
        scoreLabel.setBackground(SCORE_BG);
        scoreLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SCORE_BORDER),
                new EmptyBorder(6, 12, 6, 12)));
        scoreLabel.setFont(OPTION_FONT);
        scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scoreLabel.setMaximumSize(new Dimension(160, 30));
        card.add(scoreLabel);

        add(card);
    }

    private void showQuestion() {
        topicLabel.setText("<html><div style='text-align:center;'>"
                + QUESTIONS[currentQuestion] + "</div></html>");
        for (JCheckBox cb : checkBoxes) {
            cb.setSelected(false);
        }
    }

    private class SubmitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int checkedCount = 0;
            boolean correctChecked = false;
            for (int i = 0; i < checkBoxes.length; i++) {
                if (checkBoxes[i].isSelected()) {
                    checkedCount++;
                    if (i == CORRECT_INDEX[currentQuestion]) {
                        correctChecked = true;
                    }
                }
            }

            if (checkedCount == 0) {
                JOptionPane.showMessageDialog(HedgeYourBetUsingFile.this,
                        "Please select at least one answer.",
                        "No answer selected", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int pointsEarned = 0;
            if (correctChecked) {
                if (checkedCount == 1) {
                    pointsEarned = 5;
                } else if (checkedCount == 2) {
                    pointsEarned = 2;
                } else if (checkedCount == 3) {
                    pointsEarned = 1;
                }
            }
            score += pointsEarned;
            scoreLabel.setText("Score:  " + score);

            currentQuestion++;
            if (currentQuestion < QUESTIONS.length) {
                showQuestion();
            } else {
                endGame();
            }
        }
    }

    private void endGame() {
        String message;
        if (score > 21) {
            message = "Fantastic!";
        } else if (score > 15) {
            message = "Very good";
        } else {
            message = "OK";
        }

        submitButton.setEnabled(false);
        for (JCheckBox cb : checkBoxes) {
            cb.setEnabled(false);
        }

        // Persist this game's score so it becomes next run's "previous score"
        saveScore(score);

        JOptionPane.showMessageDialog(this,
                "Final score: " + score + " / 25\n" + message,
                "Quiz complete", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HedgeYourBetUsingFile game = new HedgeYourBetUsingFile();
            game.setVisible(true);
        });
    }
}
