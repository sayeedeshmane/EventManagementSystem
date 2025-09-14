package app.service;
import app.dao.UserDAO;
import app.models.User;
import java.sql.SQLException;

public class AuthService {
    public static User register(String username, String password, String fullName, String email, String role) throws SQLException {
        if(username==null || username.length()<3) throw new IllegalArgumentException("username too short");
        if(password==null || password.length()<4) throw new IllegalArgumentException("password too short");
        if(UserDAO.findByUsername(username)!=null) throw new IllegalArgumentException("username exists");
        User u = new User();
        u.setUsername(username); u.setPassword(password); u.setFullName(fullName); u.setEmail(email); u.setRole(role==null?"USER":role);
        return UserDAO.create(u);
    }

    public static User login(String username, String password) throws SQLException {
        if(username==null || password==null) return null;
        return UserDAO.authenticate(username, password);
    }
}
