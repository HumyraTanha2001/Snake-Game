// PART 5 of 5 (b) - Leaderboard screen (SELECT + JOIN from MySQL)
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

public class LeaderboardPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Rank", "Player", "Score", "Level", "Date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JComboBox<String> filter =
            new JComboBox<>(new String[]{"All levels", "Easy", "Medium", "Hard"});
    private final JLabel status = new JLabel(" ");

    LeaderboardPanel(SnakeApp app) {
        setBackground(SnakeApp.BG);
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        // Top: title and level filter
        JLabel title = new JLabel("Leaderboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(SnakeApp.LIGHT);
        filter.addActionListener(e -> refresh());
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(filter, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Center: table
        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setBackground(SnakeApp.CARD);
        table.setForeground(SnakeApp.TEXT);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(SnakeApp.BG);
        table.getTableHeader().setForeground(SnakeApp.MUTED);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        table.getColumnModel().getColumn(3).setMaxWidth(90);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setHorizontalAlignment(col == 1 ? LEFT : CENTER);
                setBackground(row % 2 == 0 ? SnakeApp.CARD : new Color(0x1D3A27));
                setForeground(row == 0 ? SnakeApp.GOLD : SnakeApp.TEXT); // top player in gold
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(SnakeApp.CARD);
        scroll.setBorder(BorderFactory.createLineBorder(SnakeApp.BORDER));
        add(scroll, BorderLayout.CENTER);

        // Bottom: status and buttons
        status.setForeground(SnakeApp.MUTED);
        status.setFont(new Font("SansSerif", Font.PLAIN, 13));
        status.setAlignmentX(CENTER_ALIGNMENT);
        RoundButton back = new RoundButton("Back", true);
        back.setPreferredSize(new Dimension(130, 38));
        back.setMaximumSize(new Dimension(130, 38));
        back.addActionListener(e -> app.go("home"));
        RoundButton clear = new RoundButton("Clear scores", false);
        clear.setPreferredSize(new Dimension(130, 38));
        clear.setMaximumSize(new Dimension(130, 38));
        clear.addActionListener(e -> clearScores());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(back);
        buttons.add(clear);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(status);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(buttons);
        add(bottom, BorderLayout.SOUTH);
    }

    private String selectedLevel() {
        String s = (String) filter.getSelectedItem();
        return "All levels".equals(s) ? null : s;
    }

    // Load the top scores from MySQL
    void refresh() {
        model.setRowCount(0);
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy HH:mm");
            List<Object[]> rows = DatabaseManager.topScores(selectedLevel());
            int rank = 1;
            for (Object[] r : rows) {
                model.addRow(new Object[]{rank++, r[0], r[1], r[2], fmt.format((Timestamp) r[3])});
            }
            status.setText(rows.isEmpty() ? "No scores yet. Play a game to get on the board." : " ");
        } catch (Exception ex) {
            status.setText("Could not load scores. Check MySQL connection.");
        }
    }

    // DELETE saved scores for the selected level (or all)
    private void clearScores() {
        String lvl = selectedLevel();
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete " + (lvl == null ? "all" : lvl) + " scores?",
                "Clear scores", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            DatabaseManager.clearScores(lvl);
        } catch (Exception ex) {
            status.setText("Could not clear scores: " + ex.getMessage());
            return;
        }
        refresh();
    }
}