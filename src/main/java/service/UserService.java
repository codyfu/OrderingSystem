package service;

import exception.OrderException;
import model.User;

public interface UserService {
    void initializeDatabase() throws OrderException;
    User register(String account, String password, String name) throws OrderException;
    User login(String account, String password) throws OrderException;
}
