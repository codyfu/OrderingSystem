package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 訂單主表。
 * userName 來自 JOIN users 查詢結果，供畫面顯示結帳人姓名。
 */
public class Order {
    private Integer id;
    private Integer userId;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private String userName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    @Override
    public String toString() {
        return "#" + id + " - " + (userName == null ? "" : userName) + " - $" + totalAmount;
    }
}
