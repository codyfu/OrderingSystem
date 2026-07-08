package dao;

import exception.OrderException;
import model.User;

public interface UserDao {
    void initializeDatabase() throws OrderException;
    User register(User user) throws OrderException;
    User login(String account, String password) throws OrderException;
}
