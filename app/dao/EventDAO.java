package app.dao;
import app.DBConnection;
import app.models.Event;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EventDAO {
    public static Event create(Event e) throws SQLException {
        String sql = "INSERT INTO events(name,description,event_date,capacity,venue,organizer_id) VALUES(?,?,?,?,?,?)";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, e.getName());
            ps.setString(2, e.getDescription());
            ps.setDate(3, Date.valueOf(e.getEventDate()));
            ps.setInt(4, e.getCapacity());
            ps.setString(5, e.getVenue());
            ps.setInt(6, e.getOrganizerId());
            ps.executeUpdate();
            try(ResultSet g=ps.getGeneratedKeys()){ if(g.next()) e.setId(g.getInt(1)); }
            return e;
        }
    }

    public static Event findById(int id) throws SQLException {
        String sql = "SELECT * FROM events WHERE id=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()){
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public static List<Event> listAll() throws SQLException {
        String sql = "SELECT * FROM events ORDER BY event_date";
        List<Event> out = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()){
            while(rs.next()) out.add(mapRow(rs));
        }
        return out;
    }

    public static boolean update(Event e) throws SQLException {
        String sql = "UPDATE events SET name=?, description=?, event_date=?, capacity=?, venue=? WHERE id=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, e.getName()); ps.setString(2, e.getDescription());
            ps.setDate(3, Date.valueOf(e.getEventDate())); ps.setInt(4, e.getCapacity()); ps.setString(5, e.getVenue());
            ps.setInt(6, e.getId());
            return ps.executeUpdate()>0;
        }
    }

    public static boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM events WHERE id=?";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1,id);
            return ps.executeUpdate()>0;
        }
    }

    public static List<Event> searchByName(String q) throws SQLException {
        String sql = "SELECT * FROM events WHERE name LIKE ? ORDER BY event_date";
        List<Event> out = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, "%" + q + "%");
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) out.add(mapRow(rs)); }
        }
        return out;
    }

    public static List<Event> filterByDate(LocalDate date) throws SQLException {
        String sql = "SELECT * FROM events WHERE event_date = ? ORDER BY event_date";
        List<Event> out = new ArrayList<>();
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setDate(1, Date.valueOf(date));
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) out.add(mapRow(rs)); }
        }
        return out;
    }

    private static Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setDescription(rs.getString("description"));
        e.setEventDate(rs.getDate("event_date").toLocalDate());
        e.setCapacity(rs.getInt("capacity"));
        e.setVenue(rs.getString("venue"));
        e.setOrganizerId(rs.getInt("organizer_id"));
        return e;
    }
}
