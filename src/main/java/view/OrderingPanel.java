package view;

import controller.OrderController;
import exception.OrderException;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.OrderItemTableModel;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 可重用的點餐面板。
 * 外帶與「內用各桌」共用此元件；內用時可傳入「返回桌位」與「結帳後」回呼。
 * 左側餐點按鈕、中間明細 JTable、右側收據 JTextArea，可列印 / 匯出 Excel。
 */
public class OrderingPanel extends JPanel {

    private static final String SHOP_NAME = "速食點餐系統";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final User loginUser;
    private final List<MenuItem> menuItems;
    private final Runnable afterCheckout;
    private final Runnable onBack;

    private final OrderController orderController = new OrderController();
    private final List<OrderItem> currentItems = new ArrayList<>();

    // 結帳後保留最近一筆訂單資料，供列印 / 匯出收據使用
    private int lastOrderId = -1;
    private LocalDateTime lastOrderTime;
    private List<OrderItem> lastOrderItems = new ArrayList<>();

    private final OrderItemTableModel tableModel = new OrderItemTableModel();
    private JTable itemTable;
    private JLabel totalLabel;
    private JTextArea receiptArea;

    /**
     * @param loginUser     操作員
     * @param menuItems     菜單（由外層載入一次後傳入）
     * @param afterCheckout 結帳成功後的回呼（內用：返回桌位總覽）；外帶傳 null
     * @param onBack        「返回桌位」按鈕的動作；外帶傳 null（不顯示返回鈕）
     */
    public OrderingPanel(User loginUser, List<MenuItem> menuItems, Runnable afterCheckout, Runnable onBack) {
        this.loginUser = loginUser;
        this.menuItems = new ArrayList<>(menuItems);
        this.afterCheckout = afterCheckout;
        this.onBack = onBack;
        initComponents();
        refreshTable();
    }

    /** 目前明細是否為空（供內用桌位狀態判斷） */
    public boolean isCartEmpty() {
        return currentItems.isEmpty();
    }

    /** 目前總金額（供內用桌位狀態顯示） */
    public BigDecimal getCartTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : currentItems) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /** 清空購物車與收據（供內用「清桌」使用） */
    public void resetCart() {
        currentItems.clear();
        lastOrderId = -1;
        lastOrderTime = null;
        lastOrderItems.clear();
        receiptArea.setText("（結帳後顯示收據）");
        refreshTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 內用時，上方放「返回桌位」按鈕
        if (onBack != null) {
            JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton backButton = new JButton("⟵ 返回桌位");
            backButton.addActionListener(e -> onBack.run());
            backPanel.add(backButton);
            add(backPanel, BorderLayout.NORTH);
        }

        add(createMenuPanel(), BorderLayout.WEST);

        // 中間：左邊明細表格、右邊收據預覽，並排可拖拉調整
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createCartPanel(), createReceiptPanel());
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    // 左側：依分類顯示餐點按鈕
    private JPanel createMenuPanel() {
        Map<String, List<MenuItem>> grouped = new LinkedHashMap<>();
        for (MenuItem item : menuItems) {
            grouped.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        }

        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        for (Map.Entry<String, List<MenuItem>> entry : grouped.entrySet()) {
            JPanel categoryPanel = new JPanel(new GridLayout(0, 2, 6, 6));
            categoryPanel.setBorder(BorderFactory.createTitledBorder(entry.getKey()));
            for (MenuItem item : entry.getValue()) {
                JButton button = new JButton(item.getName() + "  $" + item.getPrice());
                button.addActionListener(e -> addItem(item));
                categoryPanel.add(button);
            }
            panel.add(categoryPanel);
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setPreferredSize(new java.awt.Dimension(340, 0));
        wrapper.add(scrollPane, BorderLayout.CENTER);
        return wrapper;
    }

    // 中間左：購物車明細表格 + 數量調整
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("本次訂單明細"));

        itemTable = new JTable(tableModel);
        itemTable.setRowHeight(26);
        itemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // 雙擊明細列 = 數量 +1
        itemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    changeQuantity(itemTable.getSelectedRow(), 1);
                }
            }
        });
        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JPanel adjustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton minusButton = new JButton("-1");
        JButton plusButton = new JButton("+1");
        JButton removeButton = new JButton("移除選取");
        minusButton.addActionListener(e -> changeQuantity(itemTable.getSelectedRow(), -1));
        plusButton.addActionListener(e -> changeQuantity(itemTable.getSelectedRow(), 1));
        removeButton.addActionListener(e -> removeSelectedItem());
        adjustPanel.add(minusButton);
        adjustPanel.add(plusButton);
        adjustPanel.add(removeButton);
        panel.add(adjustPanel, BorderLayout.SOUTH);

        return panel;
    }

    // 中間右：收據預覽（JTextArea）+ 列印 / 匯出 Excel
    private JPanel createReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("收據預覽"));

        receiptArea = new JTextArea(15, 30);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setText("（結帳後顯示收據）");
        panel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printButton = new JButton("列印收據");
        JButton exportButton = new JButton("匯出 Excel 收據");
        printButton.addActionListener(e -> printReceipt());
        exportButton.addActionListener(e -> exportReceiptFile());
        buttonPanel.add(printButton);
        buttonPanel.add(exportButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // 下方：總金額 + 結帳 / 清空 / 歷史訂單
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalLabel = new JLabel("總金額：$0");
        JButton clearButton = new JButton("清空");
        JButton historyButton = new JButton("歷史訂單");
        JButton checkoutButton = new JButton("結帳");

        clearButton.addActionListener(e -> clearCart());
        historyButton.addActionListener(e -> showHistory());
        checkoutButton.addActionListener(e -> checkout());

        panel.add(totalLabel);
        panel.add(clearButton);
        panel.add(historyButton);
        panel.add(checkoutButton);
        return panel;
    }

    // 加入餐點到明細（已有則數量 +1）
    private void addItem(MenuItem menuItem) {
        for (OrderItem item : currentItems) {
            if (item.getMenuItemId().equals(menuItem.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                recalcSubtotal(item);
                refreshTable();
                return;
            }
        }
        OrderItem item = new OrderItem();
        item.setMenuItemId(menuItem.getId());
        item.setItemName(menuItem.getName());
        item.setUnitPrice(menuItem.getPrice());
        item.setQuantity(1);
        item.setSubtotal(menuItem.getPrice());
        currentItems.add(item);
        refreshTable();
    }

    // 調整選取列數量
    private void changeQuantity(int rowIndex, int delta) {
        if (rowIndex < 0 || rowIndex >= currentItems.size()) {
            return;
        }
        OrderItem item = currentItems.get(rowIndex);
        int newQty = item.getQuantity() + delta;
        if (newQty <= 0) {
            currentItems.remove(rowIndex);
        } else {
            item.setQuantity(newQty);
            recalcSubtotal(item);
        }
        refreshTable();
    }

    private void removeSelectedItem() {
        int rowIndex = itemTable.getSelectedRow();
        if (rowIndex < 0 || rowIndex >= currentItems.size()) {
            return;
        }
        currentItems.remove(rowIndex);
        refreshTable();
    }

    private void recalcSubtotal(OrderItem item) {
        BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        item.setSubtotal(subtotal);
    }

    private void refreshTable() {
        tableModel.setRows(currentItems);
        totalLabel.setText("總金額：$" + getCartTotal());
    }

    private void clearCart() {
        currentItems.clear();
        refreshTable();
    }

    // 結帳：儲存訂單與明細，並顯示收據
    private void checkout() {
        try {
            if (currentItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "購物車是空的");
                return;
            }
            int orderId = orderController.checkout(loginUser.getId(), currentItems);

            // 快照這筆訂單，供列印 / 匯出收據
            lastOrderId = orderId;
            lastOrderTime = LocalDateTime.now();
            lastOrderItems = new ArrayList<>(currentItems);

            // 顯示收據到 JTextArea
            receiptArea.setText(buildReceiptText(orderId, loginUser.getName(), lastOrderTime, lastOrderItems));
            receiptArea.setCaretPosition(0);

            JOptionPane.showMessageDialog(this, "結帳成功！取餐序號：" + orderId);
            clearCart();
            if (afterCheckout != null) {
                afterCheckout.run();
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    // 列印收據：使用 JTextArea 內建的列印對話框
    private void printReceipt() {
        if (lastOrderId <= 0) {
            JOptionPane.showMessageDialog(this, "尚無可列印的收據，請先結帳");
            return;
        }
        try {
            boolean done = receiptArea.print();
            if (!done) {
                JOptionPane.showMessageDialog(this, "已取消列印");
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "列印失敗：" + ex.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 匯出 Excel 收據（POI 套版）
    private void exportReceiptFile() {
        if (lastOrderId <= 0) {
            JOptionPane.showMessageDialog(this, "尚無可匯出的收據，請先結帳");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("receipt_" + lastOrderId + ".xlsx"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File output = chooser.getSelectedFile();
        if (!output.getName().toLowerCase().endsWith(".xlsx")) {
            output = new File(output.getParentFile(), output.getName() + ".xlsx");
        }
        try {
            orderController.exportReceipt(SHOP_NAME, lastOrderId, loginUser.getName(),
                    lastOrderTime, lastOrderItems, output);
            JOptionPane.showMessageDialog(this, "Excel 收據已匯出：" + output.getAbsolutePath());
        } catch (Exception e) {
            showError(e);
        }
    }

    // 組純文字收據（顯示於 JTextArea）
    private String buildReceiptText(int orderId, String userName, LocalDateTime createdAt, List<OrderItem> items) {
        StringBuilder sb = new StringBuilder();
        BigDecimal total = BigDecimal.ZERO;
        sb.append("==============================\n");
        sb.append("        ").append(SHOP_NAME).append(" 收據\n");
        sb.append("==============================\n");
        sb.append("訂單編號：").append(orderId).append("\n");
        sb.append("結帳人　：").append(userName).append("\n");
        sb.append("結帳時間：").append(createdAt == null ? "" : createdAt.format(FMT)).append("\n");
        sb.append("------------------------------\n");
        sb.append("明細\n");
        for (OrderItem item : items) {
            sb.append(item.getQuantity()).append(" x ")
                    .append(item.getItemName())
                    .append("  $").append(item.getUnitPrice())
                    .append(" = $").append(item.getSubtotal()).append("\n");
            total = total.add(item.getSubtotal());
        }
        sb.append("------------------------------\n");
        sb.append("合計：$").append(total).append("\n");
        sb.append("==============================\n");
        sb.append("        謝謝光臨！\n");
        return sb.toString();
    }

    // 歷史訂單（展示 JOIN users 與 JOIN menu_items）
    private void showHistory() {
        try {
            List<Order> orders = orderController.findAllOrders();
            if (orders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "尚無歷史訂單");
                return;
            }
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "歷史訂單");
            dialog.setModal(true);
            dialog.setSize(720, 460);
            dialog.setLocationRelativeTo(this);

            JList<Order> orderList = new JList<>(orders.toArray(new Order[0]));
            orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            OrderItemTableModel detailModel = new OrderItemTableModel();
            JTable detailTable = new JTable(detailModel);
            detailTable.setRowHeight(24);

            JLabel infoLabel = new JLabel("請選擇左方訂單");
            orderList.addListSelectionListener(e -> {
                if (e.getValueIsAdjusting()) {
                    return;
                }
                Order selected = orderList.getSelectedValue();
                if (selected == null) {
                    return;
                }
                try {
                    String time = selected.getCreatedAt() == null ? ""
                            : selected.getCreatedAt().format(FMT);
                    infoLabel.setText("訂單 #" + selected.getId()
                            + "  結帳人：" + selected.getUserName()
                            + "  金額：$" + selected.getTotalAmount()
                            + "  時間：" + time);
                    detailModel.setRows(orderController.findItemsByOrderId(selected.getId()));
                } catch (OrderException ex) {
                    showError(ex);
                }
            });

            JPanel leftPanel = new JPanel(new BorderLayout());
            leftPanel.setBorder(BorderFactory.createTitledBorder("訂單清單（含結帳人）"));
            leftPanel.add(new JScrollPane(orderList), BorderLayout.CENTER);
            leftPanel.setPreferredSize(new java.awt.Dimension(280, 0));

            JPanel rightPanel = new JPanel(new BorderLayout());
            rightPanel.add(infoLabel, BorderLayout.NORTH);
            rightPanel.add(new JScrollPane(detailTable), BorderLayout.CENTER);

            dialog.getContentPane().add(leftPanel, BorderLayout.WEST);
            dialog.getContentPane().add(rightPanel, BorderLayout.CENTER);
            dialog.setVisible(true);
        } catch (Exception e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, e.getMessage(), "錯誤", JOptionPane.ERROR_MESSAGE);
    }
}
