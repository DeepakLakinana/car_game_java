import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:game.db";

    private String playerName = "Player";
    private int highScore = 0;
    private boolean policeUnlocked = false;

    public void initDatabase() {
        String createTable = "CREATE TABLE IF NOT EXISTS player_data ("
                + "id INTEGER PRIMARY KEY, "
                + "player_name TEXT, "
                + "high_score INTEGER, "
                + "police_unlocked INTEGER"
                + ")";
        String insertDefault = "INSERT OR IGNORE INTO player_data (id, player_name, high_score, police_unlocked) "
                + "VALUES (1, 'Player', 0, 0)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTable);
            stmt.execute(insertDefault);
        } catch (SQLException e) {
            System.out.println("Database init error: " + e.getMessage());
        }
    }

    public void loadData() {
        String sql = "SELECT player_name, high_score, police_unlocked FROM player_data WHERE id = 1";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                playerName = rs.getString("player_name");
                highScore = rs.getInt("high_score");
                policeUnlocked = rs.getInt("police_unlocked") == 1;
            }
        } catch (SQLException e) {
            System.out.println("Database load error: " + e.getMessage());
        }
    }

    public void saveData(String name, int highScore, boolean policeUnlocked) {
        String sql = "UPDATE player_data SET player_name = ?, high_score = ?, police_unlocked = ? WHERE id = 1";

        this.playerName = name;
        this.highScore = highScore;
        this.policeUnlocked = policeUnlocked;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, highScore);
            pstmt.setInt(3, policeUnlocked ? 1 : 0);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Database save error: " + e.getMessage());
        }
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isPoliceUnlocked() {
        return policeUnlocked;
    }
}
