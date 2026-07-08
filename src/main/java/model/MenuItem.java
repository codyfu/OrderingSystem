package model;

import java.math.BigDecimal;

/**
 * 餐點（名稱 / 價格 / 分類）。
 */
public class MenuItem {
    private Integer id;
    private String name;
    private BigDecimal price;
    private String category;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
