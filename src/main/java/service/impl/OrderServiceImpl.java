package service.impl;

import dao.MenuItemDao;
import dao.OrderDao;
import dao.impl.MenuItemDaoImpl;
import dao.impl.OrderDaoImpl;
import exception.OrderException;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import service.OrderService;
import util.DBUtil;
import util.ReceiptUtil;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    // 示範「一個 service 協調多個 dao」
    private final MenuItemDao menuItemDao = new MenuItemDaoImpl();
    private final OrderDao orderDao = new OrderDaoImpl();

    @Override
    public void initializeDatabase() throws OrderException {
        menuItemDao.initializeDatabase();
        orderDao.initializeDatabase();
        seedMenuIfEmpty();
    }

    // 若菜單是空的，補入預設餐點，方便課堂直接展示
    private void seedMenuIfEmpty() throws OrderException {
        if (!menuItemDao.findAll().isEmpty()) {
            return;
        }
        String sql = "INSERT INTO menu_items (name, price, category) VALUES "
                + "('牛肉漢堡', 90.00, '主食'), "
                + "('炸雞腿堡', 85.00, '主食'), "
                + "('薯條（大）', 45.00, '點心'), "
                + "('雞塊（6塊）', 50.00, '點心'), "
                + "('可樂', 30.00, '飲料'), "
                + "('咖啡', 45.00, '飲料')";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new OrderException("補入預設菜單失敗", e);
        }
    }

    @Override
    public List<MenuItem> findAllMenuItems() throws OrderException {
        return menuItemDao.findAll();
    }

    @Override
    public int checkout(int userId, List<OrderItem> items) throws OrderException {
        if (items == null || items.isEmpty()) {
            throw new OrderException("購物車是空的，無法結帳");
        }

        // 計算總金額
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (OrderItem item : items) {
            total = total.add(item.getSubtotal());
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(total);

        // 先存訂單主表，再存明細
        int orderId = orderDao.insertOrder(order);
        orderDao.insertItems(orderId, items);
        return orderId;
    }

    @Override
    public List<Order> findAllOrders() throws OrderException {
        return orderDao.findAllOrders();
    }

    @Override
    public List<OrderItem> findItemsByOrderId(int orderId) throws OrderException {
        return orderDao.findItemsByOrderId(orderId);
    }

    @Override
    public void exportReceipt(String shopName, int orderId, String userName,
                              LocalDateTime createdAt, List<OrderItem> items, File outputFile) throws OrderException {
        ReceiptUtil.exportReceipt(shopName, orderId, userName, createdAt, items, outputFile);
    }
}
