package dao.impl;

import dao.MenuItemDao;
import exception.OrderException;
import model.MenuItem;
import util.DBUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDaoImpl implements MenuItemDao {

    @Override
    public void initializeDatabase() throws OrderException {
        String createMenuTable = "CREATE TABLE IF NOT EXISTS menu_items ("
                + "id INT NOT NULL AUTO_INCREMENT,"
                + "name VARCHAR(100) NOT NULL,"
                + "price DECIMAL(10,2) NOT NULL,"
                + "category VARCHAR(50) NOT NULL,"
                + "PRIMARY KEY (id)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createMenuTable);
        } catch (SQLException e) {
            throw new OrderException("初始化 menu_items 資料表失敗", e);
        }
    }

    @Override
    public List<MenuItem> findAll() throws OrderException {
        String sql = "SELECT * FROM menu_items ORDER BY category, id";
        List<MenuItem> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapMenuItem(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new OrderException("查詢菜單失敗", e);
        }
    }

    private MenuItem mapMenuItem(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setCategory(rs.getString("category"));
        return item;
    }
}
