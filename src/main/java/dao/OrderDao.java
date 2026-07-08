package dao;

import exception.OrderException;
import model.Order;
import model.OrderItem;

import java.util.List;

public interface OrderDao {
    void initializeDatabase() throws OrderException;

    // 新增訂單主表，回傳自動產生的訂單 ID
    int insertOrder(Order order) throws OrderException;

    // 新增訂單明細（批次）
    void insertItems(int orderId, List<OrderItem> items) throws OrderException;

    // 訂單清單 JOIN users，帶出結帳人姓名
    List<Order> findAllOrders() throws OrderException;

    // 訂單明細 JOIN menu_items，帶出餐點名稱
    List<OrderItem> findItemsByOrderId(int orderId) throws OrderException;
}
