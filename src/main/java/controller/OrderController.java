package controller;

import exception.OrderException;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import service.OrderService;
import service.impl.OrderServiceImpl;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

public class OrderController {

    private final OrderService orderService = new OrderServiceImpl();

    public void initializeDatabase() throws OrderException {
        orderService.initializeDatabase();
    }

    public List<MenuItem> findAllMenuItems() throws OrderException {
        return orderService.findAllMenuItems();
    }

    public int checkout(int userId, List<OrderItem> items) throws OrderException {
        return orderService.checkout(userId, items);
    }

    public List<Order> findAllOrders() throws OrderException {
        return orderService.findAllOrders();
    }

    public List<OrderItem> findItemsByOrderId(int orderId) throws OrderException {
        return orderService.findItemsByOrderId(orderId);
    }

    public void exportReceipt(String shopName, int orderId, String userName,
                              LocalDateTime createdAt, List<OrderItem> items, File outputFile) throws OrderException {
        orderService.exportReceipt(shopName, orderId, userName, createdAt, items, outputFile);
    }
}
