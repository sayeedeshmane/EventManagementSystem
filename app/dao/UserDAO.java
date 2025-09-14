package app.dao;
import app.DBConnection;
import app.models.User;
import java.sql.*;

public class UserDAO {
    public static User findByUsername(String username) throws SQLException {
        String sql = "SELECT id,username,password,role,full_name,email FROM users WHERE username=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    u.setFullName(rs.getString("full_name"));
                    u.setEmail(rs.getString("email"));
                    return u;
                }
            }
        }
        return null;
    }

    public static User create(User u) throws SQLException {
        String sql = "INSERT INTO users(username,password,role,full_name,email) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername()); ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole()==null?"USER":u.getRole());
            ps.setString(4, u.getFullName()); ps.setString(5, u.getEmail());
            ps.executeUpdate();
            try (ResultSet g = ps.getGeneratedKeys()) { if (g.next()) u.setId(g.getInt(1)); }
            u.setPassword(null);
            return u;
        }
    }

    public static User authenticate(String username, String password) throws SQLException {
        User u = findByUsername(username);
        if (u != null && u.getPassword().equals(password)) {
            u.setPassword(null);
            return u;
        }
        return null;
    }

    public static boolean update(User u) throws SQLException {
        String sql = "UPDATE users SET full_name=?, email=?, password=? WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword()==null?"":u.getPassword());
            ps.setInt(4, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate()>0;
        }
    }
}
