package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * 訂單明細表格模型，提供給 JTable 使用。
 */
public class OrderItemTableModel extends AbstractTableModel {

    private final String[] columns = {
            "餐點名稱", "單價", "數量", "小計"
    };

    private List<OrderItem> rows = new ArrayList<>();

    public void setRows(List<OrderItem> rows) {
        this.rows = rows == null ? new ArrayList<>() : rows;
        fireTableDataChanged();
    }

    public List<OrderItem> getRows() {
        return rows;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        OrderItem row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0: return row.getItemName();
            case 1: return row.getUnitPrice();
            case 2: return row.getQuantity();
            case 3: return row.getSubtotal();
            default: return null;
        }
    }
}
