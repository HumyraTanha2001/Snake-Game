// PART 2 of 5 - Home page (logo, player name, menu, sound toggle)
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class HomePanel extends JPanel {

    private final SnakeApp app;
    private final JTextField nameField = new JTextField();
    private final JLabel error = label(" ", 13, false, SnakeApp.RED);

    HomePanel(SnakeApp app) {
        this.app = app;
        setBackground(SnakeApp.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // Sound toggle, top right
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        top.setOpaque(false);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        RoundButton sound = new RoundButton(soundText(), false);
        sound.setPreferredSize(new Dimension(130, 32));
        sound.setMaximumSize(new Dimension(130, 32));
        sound.addActionListener(e -> {
            SoundManager.setEnabled(!SoundManager.isEnabled());
            sound.setText(soundText());
        });
        top.add(sound);
        add(top);
        add(Box.createVerticalStrut(10));

        // Logo and title
        add(new SnakeLogo());
        add(label("SNAKE GAME", 44, true, SnakeApp.LIGHT));
        add(label("Eat. Grow. Survive.", 14, false, SnakeApp.MUTED));
        add(Box.createVerticalStrut(24));

        // Player name
        add(label("Player name", 13, false, SnakeApp.MUTED));
        add(Box.createVerticalStrut(4));
        nameField.setBackground(SnakeApp.CARD);
        nameField.setForeground(SnakeApp.TEXT);
        nameField.setCaretColor(SnakeApp.TEXT);
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SnakeApp.BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        nameField.setMaximumSize(new Dimension(260, 40));
        nameField.setAlignmentX(CENTER_ALIGNMENT);
        nameField.addActionListener(e -> play());
        add(nameField);
        add(error);
        add(Box.createVerticalStrut(6));

        // Menu
        addMenu("Play game", true, e -> play());
        addMenu("Difficulty", false, e -> app.go("difficulty"));
        addMenu("Leaderboard", false, e -> app.showLeaderboard());
        addMenu("Instructions", false, e -> JOptionPane.showMessageDialog(this,
                "Arrow keys or W A S D  -  move the snake\n"
                        + "P or Space  -  pause / resume\n"
                        + "R  -  restart\n"
                        + "Esc  -  back to menu\n\n"
                        + "Eat the red food to grow and score.\n"
                        + "Walls (Medium/Hard), obstacles and your own body end the game.",
                "Instructions", JOptionPane.INFORMATION_MESSAGE));
        addMenu("Exit", false, e -> System.exit(0));
        add(Box.createVerticalGlue());
    }

    private String soundText() {
        return SoundManager.isEnabled() ? "Sound: ON" : "Sound: OFF";
    }

    private void play() {
        String n = nameField.getText().trim();
        if (n.isEmpty()) {
            error.setText("Enter a player name first");
            nameField.requestFocus();
            return;
        }
        app.playerName = n.length() > 20 ? n.substring(0, 20) : n;
        error.setText(" ");
        app.startGame();
    }

    private void addMenu(String text, boolean primary, ActionListener listener) {
        RoundButton b = new RoundButton(text, primary);
        b.addActionListener(listener);
        add(b);
        add(Box.createVerticalStrut(8));
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }

    // Small snake and apple logo
    private static class SnakeLogo extends JComponent {
        SnakeLogo() {
            setPreferredSize(new Dimension(240, 50));
            setMaximumSize(new Dimension(240, 50));
            setAlignmentX(CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = (getWidth() - 200) / 2;
            int y = 14;
            for (int i = 0; i < 5; i++) {
                g2.setColor(i == 4 ? SnakeApp.LIGHT : SnakeApp.GREEN);
                g2.fillRoundRect(x + i * 20, y, 18, 18, 6, 6);
            }
            g2.setColor(SnakeApp.BG);
            g2.fillOval(x + 4 * 20 + 11, y + 4, 4, 4);
            g2.setColor(SnakeApp.RED);
            g2.fillOval(x + 150, y - 1, 20, 20);
            g2.dispose();
        }
    }
}
