import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class DatabaseManager {
    private static final String URL =
            "jdbc:mysql://localhost:3306/snake_game_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
private static final String PASSWORD = "NewPass123!"; 

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static void init() throws SQLException {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS Player ("
                    + "player_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "player_name VARCHAR(20) NOT NULL UNIQUE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS GameSession ("
                    + "session_id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "player_id INT NOT NULL, "
                    + "score INT NOT NULL, "
                    + "level VARCHAR(10) NOT NULL, "
                    + "played_at DATETIME DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (player_id) REFERENCES Player(player_id) ON DELETE CASCADE)");
        }
    }

    private static int findOrCreatePlayer(Connection c, String name) throws SQLException {
        try (PreparedStatement find = c.prepareStatement("SELECT player_id FROM Player WHERE player_name = ?")) {
            find.setString(1, name);
            try (ResultSet rs = find.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        try (PreparedStatement ins = c.prepareStatement(
                "INSERT INTO Player (player_name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, name);
            ins.executeUpdate();
            try (ResultSet keys = ins.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    static void saveScore(String name, int score, String level) throws SQLException {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO GameSession (player_id, score, level) VALUES (?, ?, ?)")) {
            ps.setInt(1, findOrCreatePlayer(c, name));
            ps.setInt(2, score);
            ps.setString(3, level);
            ps.executeUpdate();
        }
    }

    static int getHighScore() throws SQLException {
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(score), 0) FROM GameSession")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    static List<Object[]> topScores(String level) throws SQLException {
        String sql = "SELECT p.player_name, g.score, g.level, g.played_at "
                + "FROM GameSession g JOIN Player p ON g.player_id = p.player_id "
                + (level == null ? "" : "WHERE g.level = ? ")
                + "ORDER BY g.score DESC, g.played_at ASC LIMIT 20";
        List<Object[]> rows = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (level != null) ps.setString(1, level);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getString(3), rs.getTimestamp(4)});
                }
            }
        }
        return rows;
    }

    static void clearScores(String level) throws SQLException {
        String sql = level == null ? "DELETE FROM GameSession" : "DELETE FROM GameSession WHERE level = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (level != null) ps.setString(1, level);
            ps.executeUpdate();
        }
    }
}