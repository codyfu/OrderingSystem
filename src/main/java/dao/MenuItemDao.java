package dao;

import exception.OrderException;
import model.MenuItem;

import java.util.List;

public interface MenuItemDao {
    void initializeDatabase() throws OrderException;
    List<MenuItem> findAll() throws OrderException;
}
