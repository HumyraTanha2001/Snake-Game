// PART 4 of 5 - Gameplay screen (snake movement, food, obstacles, scoring, keyboard)
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel {

    static final int UNIT = 25, COLS = 24, ROWS = 24, HUD = 40;

    private final SnakeApp app;
    private final String player;
    private final Difficulty level;
    private final ArrayList<Point> snake = new ArrayList<>();
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final Random rnd = new Random();
    private final Timer timer;
    private final Board board = new Board();

    private Point food;
    private int dx, dy, nextDx, nextDy;
    private int score, highScore, startHigh;
    private boolean paused, over;

    GamePanel(SnakeApp app, String player, Difficulty level) {
        this.app = app;
        this.player = player;
        this.level = level;

        try {
            startHigh = DatabaseManager.getHighScore();
        } catch (Exception ex) {
            startHigh = 0; // database offline: game still works
        }
        highScore = startHigh;

        setLayout(new BorderLayout());
        setBackground(SnakeApp.BG);
        timer = new Timer(level.delay, e -> tick());
        resetGame();

        add(board, BorderLayout.CENTER);
        add(controls(), BorderLayout.SOUTH);
    }

    // ---------- game flow ----------
    private void resetGame() {
        snake.clear();
        obstacles.clear();
        snake.add(new Point(7, 12));
        snake.add(new Point(6, 12));
        snake.add(new Point(5, 12));
        dx = 1; dy = 0; nextDx = 1; nextDy = 0;
        score = 0;
        paused = false;
        over = false;
        for (int i = 0; i < level.obstacles; i++) {
            Point p;
            do {
                p = new Point(rnd.nextInt(COLS), rnd.nextInt(ROWS));
            } while ((p.y >= 11 && p.y <= 13) || obstacles.contains(p)); // keep the start row clear
            obstacles.add(p);
        }
        spawnFood();
    }

    void begin() {
        timer.start();
        SwingUtilities.invokeLater(board::requestFocusInWindow);
    }

    void stop() {
        timer.stop();
    }

    private void restart() {
        timer.stop();
        resetGame();
        board.repaint();
        begin();
    }

    private void goMenu() {
        app.go("home");
    }

    private void togglePause() {
        if (over) return;
        paused = !paused;
        board.repaint();
    }

    private void spawnFood() {
        do {
            food = new Point(rnd.nextInt(COLS), rnd.nextInt(ROWS));
        } while (snake.contains(food) || obstacles.contains(food));
    }

    private void tick() {
        if (paused || over) return;
        dx = nextDx;
        dy = nextDy;

        Point head = snake.get(0);
        int nx = head.x + dx, ny = head.y + dy;
        if (level.wrap) {
            nx = (nx + COLS) % COLS;
            ny = (ny + ROWS) % ROWS;
        } else if (nx < 0 || ny < 0 || nx >= COLS || ny >= ROWS) {
            endGame();
            return;
        }

        Point np = new Point(nx, ny);
        boolean eat = np.equals(food);
        // If not eating, the tail moves away, so it is not a collision
        int checkLen = eat ? snake.size() : snake.size() - 1;
        for (int i = 0; i < checkLen; i++) {
            if (snake.get(i).equals(np)) {
                endGame();
                return;
            }
        }
        if (obstacles.contains(np)) {
            endGame();
            return;
        }

        snake.add(0, np);
        if (eat) {
            score += level.points;
            if (score > highScore) highScore = score;
            SoundManager.effect(880, 80);
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
        board.repaint();
    }

    private void endGame() {
        over = true;
        timer.stop();
        SoundManager.effect(150, 350);
        board.repaint();
        final int finalScore = score;
        final boolean newHigh = finalScore > 0 && finalScore > startHigh;
        Timer delay = new Timer(800, e -> app.showGameOver(finalScore, newHigh));
        delay.setRepeats(false);
        delay.start();
    }

    private void turn(int ndx, int ndy) {
        if (ndx != -dx || ndy != -dy) { // no 180-degree turn
            nextDx = ndx;
            nextDy = ndy;
        }
    }

    // ---------- bottom buttons ----------
    private JPanel controls() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        p.setBackground(SnakeApp.BG);
        for (String n : new String[]{"Pause", "Restart", "Menu"}) {
            RoundButton b = new RoundButton(n, false);
            b.setPreferredSize(new Dimension(110, 34));
            b.setMaximumSize(new Dimension(110, 34));
            b.addActionListener(e -> {
                if (n.equals("Pause")) togglePause();
                else if (n.equals("Restart")) restart();
                else goMenu();
                board.requestFocusInWindow();
            });
            p.add(b);
        }
        return p;
    }

    // ---------- drawing + keyboard ----------
    private class Board extends JPanel {
        Board() {
            setPreferredSize(new Dimension(COLS * UNIT, HUD + ROWS * UNIT));
            setBackground(SnakeApp.BG);
            setFocusable(true);
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_UP, KeyEvent.VK_W -> turn(0, -1);
                        case KeyEvent.VK_DOWN, KeyEvent.VK_S -> turn(0, 1);
                        case KeyEvent.VK_LEFT, KeyEvent.VK_A -> turn(-1, 0);
                        case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> turn(1, 0);
                        case KeyEvent.VK_P, KeyEvent.VK_SPACE -> togglePause();
                        case KeyEvent.VK_R -> restart();
                        case KeyEvent.VK_ESCAPE -> goMenu();
                        default -> { }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // HUD bar: player, score, high score, level
            g2.setColor(SnakeApp.CARD);
            g2.fillRect(0, 0, getWidth(), HUD);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
            g2.setColor(SnakeApp.MUTED);
            String shown = player.length() > 12 ? player.substring(0, 12) + "..." : player;
            g2.drawString("Player: " + shown, 12, 26);
            g2.setColor(SnakeApp.LIGHT);
            g2.drawString("Score: " + score, 210, 26);
            g2.setColor(SnakeApp.GOLD);
            g2.drawString("High: " + highScore, 330, 26);
            g2.setColor(SnakeApp.MUTED);
            g2.drawString(level.label, 500, 26);

            // Checkerboard field
            for (int y = 0; y < ROWS; y++) {
                for (int x = 0; x < COLS; x++) {
                    g2.setColor((x + y) % 2 == 0 ? new Color(0x102A1B) : new Color(0x12311F));
                    g2.fillRect(x * UNIT, HUD + y * UNIT, UNIT, UNIT);
                }
            }

            // Obstacles
            g2.setColor(new Color(0x6B7280));
            for (Point o : obstacles) {
                g2.fillRoundRect(o.x * UNIT + 1, HUD + o.y * UNIT + 1, UNIT - 2, UNIT - 2, 6, 6);
            }

            // Food
            g2.setColor(SnakeApp.RED);
            g2.fillOval(food.x * UNIT + 3, HUD + food.y * UNIT + 3, UNIT - 6, UNIT - 6);

            // Snake body and head
            for (int i = 0; i < snake.size(); i++) {
                Point p = snake.get(i);
                g2.setColor(i == 0 ? SnakeApp.LIGHT : SnakeApp.GREEN);
                g2.fillRoundRect(p.x * UNIT + 1, HUD + p.y * UNIT + 1, UNIT - 2, UNIT - 2, 10, 10);
            }

            // Eyes on the head, facing the direction of movement
            Point h = snake.get(0);
            int cx = h.x * UNIT + UNIT / 2, cy = HUD + h.y * UNIT + UNIT / 2;
            int ox = dx * 6, oy = dy * 6;
            int px = -dy * 4, py = dx * 4;
            g2.setColor(SnakeApp.BG);
            g2.fillOval(cx + ox + px - 2, cy + oy + py - 2, 5, 5);
            g2.fillOval(cx + ox - px - 2, cy + oy - py - 2, 5, 5);

            // Border
            g2.setColor(SnakeApp.BORDER);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(1, HUD + 1, COLS * UNIT - 2, ROWS * UNIT - 2);

            // Pause overlay
            if (paused) {
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, HUD, getWidth(), ROWS * UNIT);
                g2.setColor(SnakeApp.TEXT);
                g2.setFont(new Font("SansSerif", Font.BOLD, 36));
                g2.drawString("Paused", getWidth() / 2 - 80, HUD + ROWS * UNIT / 2);
            }
            g2.dispose();
        }
    }
}
