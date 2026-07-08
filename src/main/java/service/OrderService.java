package service;

import exception.OrderException;
import model.MenuItem;
import model.Order;
import model.OrderItem;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {
    void initializeDatabase() throws OrderException;
    List<MenuItem> findAllMenuItems() throws OrderException;

    // 結帳：儲存訂單主表與明細，回傳訂單 ID（取餐序號）
    int checkout(int userId, List<OrderItem> items) throws OrderException;

    List<Order> findAllOrders() throws OrderException;
    List<OrderItem> findItemsByOrderId(int orderId) throws OrderException;

    // 匯出 Excel 收據（POI 套版）
    void exportReceipt(String shopName, int orderId, String userName,
                       LocalDateTime createdAt, List<OrderItem> items, File outputFile) throws OrderException;
}
