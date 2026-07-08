package view;

import model.MenuItem;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * 內用：桌位總覽（一格一格的點餐桌），含桌位狀態機。
 *
 * 每張桌有三種狀態（獨立於購物車內容）：
 *   空桌(IDLE) → 點桌開桌 → 使用中(IN_USE) → 結帳 → 已結帳(PAID) → 清桌 → 空桌(IDLE)
 *
 * 點某張桌即切換到該桌的點餐面板（OrderingPanel）；
 * 結帳或按「返回桌位」回到總覽。每張桌有獨立的購物車（記憶體）。
 */
public class DineInPanel extends JPanel {

    private static final int TABLE_COUNT = 8;

    // 桌位狀態
    private enum TableState { IDLE, IN_USE, PAID }

    // 狀態顏色：空桌灰、使用中橘、已結帳綠
    private static final Color IDLE_COLOR = new Color(235, 235, 235);
    private static final Color IN_USE_COLOR = new Color(255, 193, 110);
    private static final Color PAID_COLOR = new Color(150, 220, 150);

    private final User loginUser;
    private final List<MenuItem> menuItems;

    private final CardLayout cards = new CardLayout();
    private final JPanel cardHolder = new JPanel(cards);
    private final OrderingPanel[] tablePanels = new OrderingPanel[TABLE_COUNT + 1];
    private final JButton[] tableButtons = new JButton[TABLE_COUNT + 1];
    private final TableState[] states = new TableState[TABLE_COUNT + 1];

    private int currentTableNo = -1; // 目前開啟哪張桌的點餐面板

    public DineInPanel(User loginUser, List<MenuItem> menuItems) {
        this.loginUser = loginUser;
        this.menuItems = menuItems;
        setLayout(new BorderLayout());
        add(cardHolder, BorderLayout.CENTER);

        for (int i = 1; i <= TABLE_COUNT; i++) {
            states[i] = TableState.IDLE;
        }

        cardHolder.add(createOverview(), "overview");
        // 每張桌一個獨立點餐面板；結帳 → onCheckoutDone，返回 → showOverview
        for (int i = 1; i <= TABLE_COUNT; i++) {
            OrderingPanel panel = new OrderingPanel(loginUser, menuItems,
                    this::onCheckoutDone, this::showOverview);
            tablePanels[i] = panel;
            cardHolder.add(panel, "table" + i);
        }
        cards.show(cardHolder, "overview");
        showOverview();
    }

    // 桌位總覽：8 格桌位按鈕
    private JPanel createOverview() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("內用 · 請選擇桌位（灰=空桌　橘=使用中　綠=已結帳）");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 4, 14, 14));
        for (int i = 1; i <= TABLE_COUNT; i++) {
            final int tableNo = i;
            JButton btn = new JButton();
            btn.setFont(btn.getFont().deriveFont(Font.BOLD, 15f));
            btn.setOpaque(true);
            btn.addActionListener(e -> openTable(tableNo));
            tableButtons[i] = btn;
            grid.add(btn);
        }
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    // 點某張桌：依狀態決定行為
    private void openTable(int tableNo) {
        switch (states[tableNo]) {
            case PAID:
                // 已結帳 → 詢問是否清桌
                int ans = JOptionPane.showConfirmDialog(this,
                        "桌 " + tableNo + " 已結帳，是否清桌恢復為空桌？",
                        "清桌", JOptionPane.YES_NO_OPTION);
                if (ans == JOptionPane.YES_OPTION) {
                    states[tableNo] = TableState.IDLE;
                    tablePanels[tableNo].resetCart();
                    showOverview();
                }
                break;
            case IDLE:
                // 空桌 → 開桌，標記為使用中
                states[tableNo] = TableState.IN_USE;
                enterTable(tableNo);
                break;
            case IN_USE:
            default:
                // 使用中 → 繼續點餐 / 結帳
                enterTable(tableNo);
                break;
        }
    }

    // 切換到某桌的點餐面板
    private void enterTable(int tableNo) {
        currentTableNo = tableNo;
        cards.show(cardHolder, "table" + tableNo);
    }

    // 結帳完成回呼：該桌標記為已結帳，回總覽
    private void onCheckoutDone() {
        if (currentTableNo > 0) {
            states[currentTableNo] = TableState.PAID;
        }
        showOverview();
    }

    /** 切回桌位總覽，並依各桌狀態刷新按鈕顯示（顏色 + 文字） */
    private void showOverview() {
        for (int i = 1; i <= TABLE_COUNT; i++) {
            JButton btn = tableButtons[i];
            OrderingPanel p = tablePanels[i];
            String text;
            Color bg;
            switch (states[i]) {
                case IN_USE:
                    if (p.isCartEmpty()) {
                        text = "桌 " + i + "<br>使用中";
                    } else {
                        text = "桌 " + i + "<br>$" + p.getCartTotal();
                    }
                    bg = IN_USE_COLOR;
                    break;
                case PAID:
                    text = "桌 " + i + "<br>✓ 已結帳";
                    bg = PAID_COLOR;
                    break;
                case IDLE:
                default:
                    text = "桌 " + i + "<br>空桌";
                    bg = IDLE_COLOR;
                    break;
            }
            btn.setText("<html><center>" + text + "</center></html>");
            btn.setBackground(bg);
        }
        cards.show(cardHolder, "overview");
    }
}
