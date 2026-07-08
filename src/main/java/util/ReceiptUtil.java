package util;

import exception.OrderException;
import model.OrderItem;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 收據工具：用 Apache POI 產生格式化的 Excel 收據（套版）。
 * 風格沿用原貸款系統 ExcelReportUtil。
 */
public class ReceiptUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReceiptUtil() {
    }

    /**
     * 產生 Excel 收據。
     *
     * @param shopName  餐廳名稱
     * @param orderId   訂單編號（取餐序號）
     * @param userName  結帳人姓名
     * @param createdAt 結帳時間
     * @param items     訂單明細
     * @param outputFile 輸出檔案（.xlsx）
     */
    public static void exportReceipt(String shopName, int orderId, String userName,
                                     LocalDateTime createdAt, List<OrderItem> items, File outputFile)
            throws OrderException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("收據");

            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle labelStyle = createLabelStyle(workbook);
            CellStyle moneyStyle = createMoneyStyle(workbook);
            CellStyle normalStyle = createNormalStyle(workbook);

            // 標題
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(1);
            titleCell.setCellValue(shopName + " 收據");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 1, 4));

            // 訂單資訊
            int row = 2;
            createCell(sheet, row, 1, "訂單編號", labelStyle);
            createCell(sheet, row, 2, "#" + orderId, normalStyle);
            row++;
            createCell(sheet, row, 1, "結帳人", labelStyle);
            createCell(sheet, row, 2, userName, normalStyle);
            row++;
            createCell(sheet, row, 1, "結帳時間", labelStyle);
            createCell(sheet, row, 2, createdAt == null ? "" : createdAt.format(FMT), normalStyle);
            row++;

            // 明細表頭
            row++;
            Row headerRow = sheet.createRow(row);
            String[] headers = {"餐點名稱", "單價", "數量", "小計"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i + 1);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            row++;

            // 明細列
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : items) {
                Row dataRow = sheet.createRow(row++);
                createCell(dataRow, 1, item.getItemName(), normalStyle);
                createNumericCell(dataRow, 2, item.getUnitPrice(), moneyStyle);
                createNumericCell(dataRow, 3, item.getQuantity(), normalStyle);
                createNumericCell(dataRow, 4, item.getSubtotal(), moneyStyle);
                total = total.add(item.getSubtotal());
            }

            // 合計
            Row totalRow = sheet.createRow(row);
            Cell totalLabel = totalRow.createCell(3);
            totalLabel.setCellValue("合計");
            totalLabel.setCellStyle(labelStyle);
            Cell totalValue = totalRow.createCell(4);
            totalValue.setCellValue(total.doubleValue());
            totalValue.setCellStyle(moneyStyle);
            row += 2;

            // 感謝詞
            Cell thanks = sheet.createRow(row).createCell(1);
            thanks.setCellValue("感謝光臨，歡迎再次蒞臨！");
            thanks.setCellStyle(normalStyle);
            sheet.addMergedRegion(new CellRangeAddress(row, row, 1, 4));

            // 欄寬
            for (int i = 1; i <= 4; i++) {
                sheet.autoSizeColumn(i);
                if (sheet.getColumnWidth(i) < 3200) {
                    sheet.setColumnWidth(i, 3200);
                }
            }

            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                workbook.write(out);
            }
        } catch (IOException e) {
            throw new OrderException("匯出 Excel 收據失敗", e);
        }
    }

    private static CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 18);
        style.setFont(font);
        return style;
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        applyBorder(style);
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static CellStyle createLabelStyle(Workbook workbook) {
        CellStyle style = createNormalStyle(workbook);
        style.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static CellStyle createMoneyStyle(Workbook workbook) {
        CellStyle style = createNormalStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"));
        return style;
    }

    private static CellStyle createNormalStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        applyBorder(style);
        return style;
    }

    private static void applyBorder(CellStyle style) {
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private static void createCell(Sheet sheet, int rowIndex, int colIndex, String value, CellStyle style) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        createCell(row, colIndex, value, style);
    }

    private static void createCell(Row row, int colIndex, String value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private static void createNumericCell(Row row, int colIndex, BigDecimal value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(value.doubleValue());
        cell.setCellStyle(style);
    }

    private static void createNumericCell(Row row, int colIndex, int value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
