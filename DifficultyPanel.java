// PART 3 of 5 - Difficulty level screen and difficulty settings
import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class DifficultyPanel extends JPanel {

    private final SnakeApp app;
    private final Map<Difficulty, RoundButton> buttons = new EnumMap<>(Difficulty.class);
    private final JTextField nameField = new JTextField();

    DifficultyPanel(SnakeApp app) {
        this.app = app;
        setBackground(SnakeApp.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Choose difficulty");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(SnakeApp.LIGHT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        add(Box.createVerticalGlue());
        add(title);
        add(Box.createVerticalStrut(24));
        JLabel nameLabel = new JLabel("Your name");
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        nameLabel.setForeground(SnakeApp.LIGHT);
        nameLabel.setAlignmentX(CENTER_ALIGNMENT);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        nameField.setHorizontalAlignment(JTextField.CENTER);
        nameField.setMaximumSize(new Dimension(460, 40));
        nameField.setPreferredSize(new Dimension(460, 40));
        nameField.setAlignmentX(CENTER_ALIGNMENT);
        add(nameLabel);
        add(Box.createVerticalStrut(6));
        add(nameField);
        add(Box.createVerticalStrut(18));

        for (Difficulty d : Difficulty.values()) {
            RoundButton b = new RoundButton(d.label + "   -   " + d.description, false);
            b.setPreferredSize(new Dimension(460, 56));
            b.setMaximumSize(new Dimension(460, 56));
            b.addActionListener(e -> {
            app.difficulty = d;
            refresh();
            });
            buttons.put(d, b);
            add(b);
            add(Box.createVerticalStrut(12));
        }

        add(Box.createVerticalStrut(12));
        RoundButton start = new RoundButton("Start game", true);
        start.addActionListener(e -> app.startGame());
        start.addActionListener(e -> {
        String n = nameField.getText().trim();
        app.playerName = n.isEmpty() ? "Guest" : n;
        app.startGame();
    });
        RoundButton back = new RoundButton("Back", false);
        back.addActionListener(e -> app.go("home"));
        add(start);
        add(Box.createVerticalStrut(8));
        add(back);
        add(Box.createVerticalGlue());

        refresh();
    }

    // Highlight the selected level
    private void refresh() {
        for (Difficulty d : Difficulty.values()) {
            buttons.get(d).setHighlight(d == app.difficulty);
        }
    }
}

// Settings for each level
enum Difficulty {
    //     label    delay(ms)  wrap   obstacles  points  description
    EASY("Easy", 140, true, 0, 10, "slow, walls wrap"),
    MEDIUM("Medium", 95, false, 0, 20, "normal speed"),
    HARD("Hard", 60, false, 8, 30, "fast, obstacles");

    final String label;
    final int delay;          // timer delay, lower = faster
    final boolean wrap;       // true = walls wrap around
    final int obstacles;      // number of blocks on the field
    final int points;         // points per food
    final String description;

    Difficulty(String label, int delay, boolean wrap, int obstacles, int points, String description) {
        this.label = label;
        this.delay = delay;
        this.wrap = wrap;
        this.obstacles = obstacles;
        this.points = points;
        this.description = description;
    }
}