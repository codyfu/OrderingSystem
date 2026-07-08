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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * 註冊視窗（獨立 JFrame）。
 * 由登入頁的「註冊」按鈕開啟；註冊成功後關閉本視窗，並把帳號帶回登入頁。
 */
public class RegisterFrame extends JFrame {

    private final UserController userController = new UserController();
    private final LoginFrame loginFrame;

    private JTextField accountField;
    private JPasswordField passwordField;
    private JTextField nameField;

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        setTitle("點餐系統 - 註冊新帳號");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(380, 240);
        setLocationRelativeTo(loginFrame);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(panel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        accountField = new JTextField(16);
        passwordField = new JPasswordField(16);
        nameField = new JTextField(16);

        addRow(panel, gbc, 0, "帳號", accountField);
        addRow(panel, gbc, 1, "密碼", passwordField);
        addRow(panel, gbc, 2, "姓名", nameField);

        JButton registerButton = new JButton("註冊");
        registerButton.addActionListener(e -> doRegister());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private void doRegister() {
        try {
            String account = accountField.getText().trim();
            String password = new String(passwordField.getPassword());
            String name = nameField.getText().trim();
            User user = userController.register(account, password, name);
            JOptionPane.showMessageDialog(this, "註冊成功：" + user.getAccount() + "，請用此帳號登入");
            loginFrame.prefillAccount(account);
            dispose();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, e.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
    }
}
