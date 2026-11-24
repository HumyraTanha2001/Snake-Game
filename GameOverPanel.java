// PART 5 of 5 (a) - Game over / score screen (INSERT into MySQL)
import javax.swing.*;
import java.awt.*;

public class GameOverPanel extends JPanel {

    private final SnakeApp app;
    private final JLabel info = label("", 15, false, SnakeApp.MUTED);
    private final JLabel scoreLabel = label("0", 64, true, SnakeApp.LIGHT);
    private final JLabel highLabel = label("New high score!", 16, true, SnakeApp.GOLD);

    private int score;
    private boolean saved;

    GameOverPanel(SnakeApp app) {
        this.app = app;
        setBackground(SnakeApp.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(Box.createVerticalGlue());
        add(label("Game over", 40, true, SnakeApp.RED));
        add(Box.createVerticalStrut(6));
        add(info);
        add(Box.createVerticalStrut(18));
        add(label("Final score", 14, false, SnakeApp.MUTED));
        add(scoreLabel);
        add(highLabel);
        add(Box.createVerticalStrut(24));

        RoundButton again = new RoundButton("Save and play again", true);
        again.addActionListener(e -> {
            saveIfNeeded();
            app.startGame();
        });
        RoundButton board = new RoundButton("Save and view leaderboard", false);
        board.addActionListener(e -> {
            saveIfNeeded();
            app.showLeaderboard();
        });
        RoundButton menu = new RoundButton("Main menu (don't save)", false);
        menu.addActionListener(e -> app.go("home"));

        add(again);
        add(Box.createVerticalStrut(8));
        add(board);
        add(Box.createVerticalStrut(8));
        add(menu);
        add(Box.createVerticalGlue());
    }

    // Called by SnakeApp when a game ends
    void setResult(int score, boolean newHigh) {
        this.score = score;
        this.saved = false;
        scoreLabel.setText(String.valueOf(score));
        highLabel.setVisible(newHigh);
        info.setText(app.playerName + "  |  " + app.difficulty.label);
    }

    // INSERT the result once per game
    private void saveIfNeeded() {
        if (saved) return;
        try {
            DatabaseManager.saveScore(app.playerName, score, app.difficulty.label);
            saved = true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Score was not saved. Check that MySQL is running and the\n"
                            + "user/password in DatabaseManager are correct.\n\n" + ex.getMessage(),
                    "Database error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }
}
