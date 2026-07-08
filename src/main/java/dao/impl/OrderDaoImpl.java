package dao.impl;

import dao.OrderDao;
import exception.OrderException;
import model.Order;
import model.OrderItem;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OrderDaoImpl implements OrderDao {

    @Override
    public void initializeDatabase() throws OrderException {
        String createOrderTable = "CREATE TABLE IF NOT EXISTS orders ("
                + "id INT NOT NULL AUTO_INCREMENT,"
                + "user_id INT NOT NULL,"
                + "total_amount DECIMAL(10,2) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "PRIMARY KEY (id),"
                + "KEY idx_orders_user_id (user_id),"
                + "CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        String createOrderItemTable = "CREATE TABLE IF NOT EXISTS order_items ("
                + "id INT NOT NULL AUTO_INCREMENT,"
                + "order_id INT NOT NULL,"
                + "menu_item_id INT NOT NULL,"
                + "quantity INT NOT NULL,"
                + "unit_price DECIMAL(10,2) NOT NULL,"
                + "subtotal DECIMAL(10,2) NOT NULL,"
                + "PRIMARY KEY (id),"
                + "KEY idx_order_items_order_id (order_id),"
                + "KEY idx_order_items_menu_item_id (menu_item_id),"
                + "CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,"
                + "CONSTRAINT fk_order_items_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createOrderTable);
            stmt.execute(createOrderItemTable);
        } catch (SQLException e) {
            throw new OrderException("初始化 orders / order_items 資料表失敗", e);
        }
    }

    @Override
    public int insertOrder(Order order) throws OrderException {
        String sql = "INSERT INTO orders (user_id, total_amount) VALUES (?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setBigDecimal(2, order.getTotalAmount());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new OrderException("新增訂單失敗：無法取得訂單 ID");
        } catch (SQLException e) {
            throw new OrderException("新增訂單失敗", e);
        }
    }

    @Override
    public void insertItems(int orderId, List<OrderItem> items) throws OrderException {
        String sql = "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, item.getMenuItemId());
                ps.setInt(3, item.getQuantity());
                ps.setBigDecimal(4, item.getUnitPrice());
                ps.setBigDecimal(5, item.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new OrderException("新增訂單明細失敗", e);
        }
    }

    // === 關聯查詢重點 ===
    // 訂單清單 JOIN users，帶出結帳人姓名（user_name）
    @Override
    public List<Order> findAllOrders() throws OrderException {
        String sql = "SELECT o.id, o.user_id, o.total_amount, o.created_at, u.name AS user_name "
                + "FROM orders o JOIN users u ON o.user_id = u.id "
                + "ORDER BY o.id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setUserId(rs.getInt("user_id"));
                order.setTotalAmount(rs.getBigDecimal("total_amount"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    order.setCreatedAt(ts.toLocalDateTime());
                }
                order.setUserName(rs.getString("user_name"));
                list.add(order);
            }
            return list;
        } catch (SQLException e) {
            throw new OrderException("查詢訂單清單失敗", e);
        }
    }

    // === 關聯查詢重點 ===
    // 訂單明細 JOIN menu_items，帶出餐點名稱（item_name）
    @Override
    public List<OrderItem> findItemsByOrderId(int orderId) throws OrderException {
        String sql = "SELECT oi.id, oi.order_id, oi.menu_item_id, mi.name AS item_name, "
                + "oi.quantity, oi.unit_price, oi.subtotal "
                + "FROM order_items oi JOIN menu_items mi ON oi.menu_item_id = mi.id "
                + "WHERE oi.order_id = ? ORDER BY oi.id";
        List<OrderItem> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setMenuItemId(rs.getInt("menu_item_id"));
                    item.setItemName(rs.getString("item_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));
                    list.add(item);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new OrderException("查詢訂單明細失敗", e);
        }
    }
}
