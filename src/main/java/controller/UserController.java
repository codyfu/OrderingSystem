package controller;

import exception.OrderException;
import model.User;
import service.UserService;
import service.impl.UserServiceImpl;

public class UserController {

    private final UserService userService = new UserServiceImpl();

    public void initializeDatabase() throws OrderException {
        userService.initializeDatabase();
    }

    public User register(String account, String password, String name) throws OrderException {
        return userService.register(account, password, name);
    }

    public User login(String account, String password) throws OrderException {
        return userService.login(account, password);
    }
}
