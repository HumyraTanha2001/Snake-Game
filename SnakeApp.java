// PART 1 of 5 - Main window, shared theme, RoundButton, background music, MySQL database
import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SnakeApp extends JFrame {

    // Theme colors (same as the GUI design)
    static final Color BG = new Color(0x0F1E17);
    static final Color CARD = new Color(0x17301F);
    static final Color BORDER = new Color(0x2F6B45);
    static final Color TEXT = new Color(0xE8F5E9);
    static final Color MUTED = new Color(0x9CCFAE);
    static final Color GREEN = new Color(0x22C55E);
    static final Color LIGHT = new Color(0x4ADE80);
    static final Color RED = new Color(0xF87171);
    static final Color GOLD = new Color(0xFBBF24);

    // Shared state between screens
    String playerName = "Guest";
    Difficulty difficulty = Difficulty.MEDIUM;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final JPanel gameHolder = new JPanel(new BorderLayout());
    private final HomePanel home; 
    private final DifficultyPanel diff;
    private final GameOverPanel over;
    private final LeaderboardPanel scores;
    private GamePanel game;

    public SnakeApp() {
        super("Snake Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try {
            DatabaseManager.init();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Database not connected. Game works, but scores will not be saved.\n" + ex.getMessage(),
                    "Warning", JOptionPane.WARNING_MESSAGE);
        }

        home = new HomePanel(this);
        diff = new DifficultyPanel(this);
        over = new GameOverPanel(this);
        scores = new LeaderboardPanel(this);

        root.add(home, "home");
        root.add(diff, "difficulty");
        root.add(gameHolder, "game");
        root.add(over, "over");
        root.add(scores, "leaderboard");

        setContentPane(root);
        setSize(640, 780);
        setResizable(false);
        setLocationRelativeTo(null);
        go("home");
        setVisible(true);
        SoundManager.startMusic();
    }

    // Switch screen. Leaving the game stops its timer.
    void go(String name) {
        if (!name.equals("game") && game != null) game.stop();
        cards.show(root, name);
    }

    void startGame() {
        if (game != null) game.stop();
        game = new GamePanel(this, playerName, difficulty);
        gameHolder.removeAll();
        gameHolder.add(game, BorderLayout.CENTER);
        gameHolder.revalidate();
        gameHolder.repaint();
        go("game");
        game.begin();
    }

    void showGameOver(int score, boolean newHigh ) {
        over.setResult(score, newHigh);
        go("over");
    }

    void showLeaderboard() {
        scores.refresh();
        go("leaderboard");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SnakeApp::new);
    }
}

// Rounded button used on all screens
class RoundButton extends JButton {
    private final boolean primary;
    private boolean highlight;

    RoundButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(new Font("SansSerif", primary ? Font.BOLD : Font.PLAIN, 15));
        setForeground(primary ? new Color(0x052E16) : SnakeApp.TEXT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.CENTER_ALIGNMENT);
        setPreferredSize(new Dimension(260, 42));
        setMaximumSize(new Dimension(260, 42));
    }

    void setHighlight(boolean h) {
        highlight = h;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean hover = getModel().isRollover();
        Color fill = primary
                ? (hover ? new Color(0x16A34A) : SnakeApp.GREEN)
                : (hover ? new Color(0x1D3A27) : SnakeApp.CARD);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(highlight ? SnakeApp.LIGHT : SnakeApp.BORDER);
        g2.setStroke(new BasicStroke(highlight ? 3f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}

// Background tune and sound effects, generated in code (no sound file needed)
class SoundManager {
    private static final float RATE = 22050f;
    private static boolean enabled = true;
    private static Clip music;

    static boolean isEnabled() {
        return enabled;
    }

    static void setEnabled(boolean on) {
        enabled = on;
        if (on) startMusic();
        else stopMusic();
    }

    static void startMusic() {
        if (!enabled) return;
        try {
            if (music == null) music = open(melody());
            if (!music.isRunning()) music.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ex) {
            System.err.println("Music not available: " + ex.getMessage()); // game still works
        }
    }

    static void stopMusic() {
        if (music != null) music.stop();
    }

    // Short effect (eat / game over)
    static void effect(int freq, int ms) {
        if (!enabled) return;
        try {
            Clip c = open(wave(freq, (int) (RATE * ms / 1000), 0.35));
            c.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) c.close();
            });
            c.start();
        } catch (Exception ex) {
            // ignore sound errors
        }
    }

    private static Clip open(byte[] pcm) throws Exception {
        AudioFormat fmt = new AudioFormat(RATE, 16, 1, true, false);
        Clip c = AudioSystem.getClip();
        c.open(fmt, pcm, 0, pcm.length);
        return c;
    }

    // A short A-minor melody, repeated forever as background music
    private static byte[] melody() {
        int[] notes = {
                440, 523, 659, 523, 392, 440, 523, 440,
                349, 440, 523, 440, 330, 392, 440, 0,
                440, 523, 659, 784, 659, 523, 440, 392,
                349, 392, 440, 0, 523, 440, 392, 440
        };
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int noteSamples = (int) (RATE * 0.2); // 0.2 seconds per note
        for (int f : notes) {
            byte[] part = wave(f, noteSamples, 0.12); // soft volume
            out.write(part, 0, part.length);
        }
        return out.toByteArray();
    }

    // Square-wave samples, 16-bit little-endian. freq 0 = silence.
    private static byte[] wave(int freq, int samples, double vol) {
        byte[] b = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            double v = 0;
            if (freq > 0) v = Math.sin(2 * Math.PI * freq * i / RATE) >= 0 ? 1 : -1;
            double env = Math.min(1.0, Math.min(i, samples - i) / 300.0); // fade to avoid clicks
            short s = (short) (v * env * vol * Short.MAX_VALUE);
            b[2 * i] = (byte) (s & 0xff);
            b[2 * i + 1] = (byte) ((s >> 8) & 0xff);
        }
        return b;
    }
}
