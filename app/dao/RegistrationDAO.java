package app.dao;
import app.DBConnection;
import java.sql.*;
import java.util.*;

public class RegistrationDAO {
    public static boolean registerUserToEvent(int userId, int eventId) throws SQLException {
        // check capacity
        String countSql = "SELECT COUNT(*) as c, e.capacity FROM registrations r JOIN events e ON r.event_id = e.id WHERE e.id = ? GROUP BY e.capacity";
        try (Connection c=DBConnection.getConnection()){
            try (PreparedStatement ps=countSql==null?null:c.prepareStatement(countSql)){
                ps.setInt(1,eventId);
                try (ResultSet rs=ps.executeQuery()){
                    if(rs.next()){
                        int ccount=rs.getInt("c"); int cap=rs.getInt("capacity");
                        if(ccount>=cap) return false;
                    }
                }
            }

            String sql = "INSERT INTO registrations(user_id, event_id) VALUES(?,?)";
            try (PreparedStatement ps= c.prepareStatement(sql)){
                ps.setInt(1,userId); ps.setInt(2,eventId);
                ps.executeUpdate();
                return true;
            } catch (SQLIntegrityConstraintViolationException ex) {
                // duplicate registration
                return false;
            }
        }
    }

    public static boolean cancelRegistration(int userId, int eventId) throws SQLException {
        String sql = "DELETE FROM registrations WHERE user_id=? AND event_id=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,userId); ps.setInt(2,eventId);
            return ps.executeUpdate()>0;
        }
    }

    public static List<Integer> getAttendeeIds(int eventId) throws SQLException {
        String sql = "SELECT user_id FROM registrations WHERE event_id=?";
        List<Integer> ids = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,eventId);
            try (ResultSet rs=ps.executeQuery()){ while(rs.next()) ids.add(rs.getInt("user_id")); }
        }
        return ids;
    }

    public static int countAttendees(int eventId) throws SQLException {
        String sql = "SELECT COUNT(*) as c FROM registrations WHERE event_id=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,eventId);
            try (ResultSet rs=ps.executeQuery()){ if(rs.next()) return rs.getInt("c"); }
        }
        return 0;
    }

    public static Map<Integer,Integer> attendeesPerEvent() throws SQLException {
        String sql = "SELECT event_id, COUNT(*) as c FROM registrations GROUP BY event_id";
        Map<Integer,Integer> m = new HashMap<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()){
            while(rs.next()) m.put(rs.getInt("event_id"), rs.getInt("c"));
        }
        return m;
    }
}
