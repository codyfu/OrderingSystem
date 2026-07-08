package view;

import controller.OrderController;
import exception.OrderException;
import model.MenuItem;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * 點餐系統主視窗。
 * 上方為歡迎列與登出；中央為「外帶 / 內用」分頁：
 *   - 外帶：單一點餐面板
 *   - 內用：8 張桌位總覽，點桌進入該桌點餐面板
 */
public class OrderingFrame extends JFrame {

    private final User loginUser;
    private final OrderController orderController = new OrderController();
    private final List<MenuItem> menuItems = new ArrayList<>();

    public OrderingFrame(User loginUser) {
        this.loginUser = loginUser;
        setTitle("點餐系統 - 操作員：" + loginUser.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        initDatabase();
        initComponents();
    }

    private void initDatabase() {
        try {
            orderController.initializeDatabase();
            menuItems.addAll(orderController.findAllMenuItems());
        } catch (OrderException e) {
            e.printStackTrace();
        }
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        mainPanel.add(createTopPanel(), BorderLayout.NORTH);

        // 外帶 / 內用 分頁；菜單載入一次後共用
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("外帶", new OrderingPanel(loginUser, menuItems, null, null));
        tabs.addTab("內用", new DineInPanel(loginUser, menuItems));
        mainPanel.add(tabs, BorderLayout.CENTER);
    }

    // 上方：歡迎列 + 登出
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Hi, " + loginUser.getName() + "（" + loginUser.getAccount() + "）"), BorderLayout.WEST);
        JButton logoutButton = new JButton("登出");
        logoutButton.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });
        panel.add(logoutButton, BorderLayout.EAST);
        return panel;
    }
}
