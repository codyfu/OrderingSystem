package service.impl;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import exception.OrderException;
import model.User;
import service.UserService;

public class UserServiceImpl implements UserService {

    private final UserDao userDao = new UserDaoImpl();

    @Override
    public void initializeDatabase() throws OrderException {
        userDao.initializeDatabase();
    }

    @Override
    public User register(String account, String password, String name) throws OrderException {
        // 基本資料檢查
        if (account == null || account.trim().isEmpty()) {
            throw new OrderException("帳號不可為空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new OrderException("密碼不可為空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new OrderException("姓名不可為空");
        }

        User user = new User();
        user.setAccount(account.trim());
        user.setPassword(password);
        user.setName(name.trim());
        return userDao.register(user);
    }

    @Override
    public User login(String account, String password) throws OrderException {
        if (account == null || account.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new OrderException("請輸入帳號與密碼");
        }
        User user = userDao.login(account.trim(), password);
        if (user == null) {
            throw new OrderException("帳號或密碼錯誤");
        }
        return user;
    }
}
