package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.GameRoom;

public class GameRoomDAO extends DAO {
    
    public GameRoomDAO() {
        super();
    }

    // Thêm phòng chơi mới
    public boolean addGameRoom(GameRoom room) {
        String sql = "INSERT INTO gameroom (player1, player2, points1, points2) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, room.getUser1().getPlayer().getId());
            pstmt.setInt(2, room.getUser2().getPlayer().getId());
            pstmt.setFloat(3, room.getUser1().getPoints());
            pstmt.setFloat(4, room.getUser2().getPoints());
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                room.setId(rs.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateGameRoom(GameRoom room) {
        String sql = "UPDATE gameroom SET points1 = ?, points2 = ? WHERE id = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setFloat(1, room.getUser1().getPoints());
            pstmt.setFloat(2, room.getUser2().getPoints());
            pstmt.setInt(3, room.getId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
