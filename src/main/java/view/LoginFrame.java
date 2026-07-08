package view;

import controller.UserController;
import exception.OrderException;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 登入頁（程式進入點）。
 * 登入成功後關閉本視窗，開啟點餐主介面；
 * 點「註冊」則開啟獨立的註冊視窗（RegisterFrame）。
 */
public class LoginFrame extends JFrame {

    private JTextField accountField;
    private JPasswordField passwordField;

    private final UserController userController = new UserController();

    public LoginFrame() {
        setTitle("點餐系統 - 登入");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 240);
        setLocationRelativeTo(null);
        initDatabase();
        initComponents();
    }

    private void initDatabase() {
        try {
            userController.initializeDatabase();
        } catch (OrderException e) {
            showError(e);
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setContentPane(mainPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        accountField = new JTextField("admin", 18);
        passwordField = new JPasswordField("admin", 18);

        addRow(mainPanel, gbc, 0, "帳號", accountField);
        addRow(mainPanel, gbc, 1, "密碼", passwordField);

        // 登入 + 註冊 按鈕並排
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton loginButton = new JButton("登入");
        JButton registerButton = new JButton("註冊");
        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> openRegister());
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        // 示範帳號提示
        JLabel hint = new JLabel("示範帳號：admin / admin");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 3;
        mainPanel.add(hint, gbc);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private void doLogin() {
        try {
            String account = accountField.getText().trim();
            String password = new String(passwordField.getPassword());
            User user = userController.login(account, password);
            JOptionPane.showMessageDialog(this, "登入成功，歡迎 " + user.getName());
            dispose();
            SwingUtilities.invokeLater(() -> new OrderingFrame(user).setVisible(true));
        } catch (Exception e) {
            showError(e);
        }
    }

    // 開啟獨立的註冊視窗
    private void openRegister() {
        new RegisterFrame(this).setVisible(true);
    }

    // 供 RegisterFrame 註冊成功後，把帳號帶回登入頁
    public void prefillAccount(String account) {
        accountField.setText(account);
        passwordField.setText("");
        passwordField.requestFocus();
    }

    private void showError(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, e.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
