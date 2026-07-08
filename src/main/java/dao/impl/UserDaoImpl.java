package dao.impl;

import dao.UserDao;
import exception.OrderException;
import model.User;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDaoImpl implements UserDao {

    @Override
    public void initializeDatabase() throws OrderException {
        String createUserTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INT NOT NULL AUTO_INCREMENT,"
                + "account VARCHAR(50) NOT NULL,"
                + "password VARCHAR(50) NOT NULL,"
                + "name VARCHAR(50) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "PRIMARY KEY (id),"
                + "UNIQUE KEY uk_users_account (account)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUserTable);
        } catch (SQLException e) {
            throw new OrderException("初始化 users 資料表失敗", e);
        }
    }

    @Override
    public User register(User user) throws OrderException {
        String sql = "INSERT INTO users (account, password, name) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getAccount());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getName());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            // 帳號重複會出現在這裡
            throw new OrderException("註冊失敗（帳號可能已存在）", e);
        }
    }

    @Override
    public User login(String account, String password) throws OrderException {
        String sql = "SELECT * FROM users WHERE account = ? AND password = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new OrderException("登入查詢失敗", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setAccount(rs.getString("account"));
        user.setPassword(rs.getString("password"));
        user.setName(rs.getString("name"));
        return user;
    }
}
