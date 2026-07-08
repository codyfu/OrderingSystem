# 點餐系統（OrderingSystem）

## 專案規格

- JDK 11
- MySQL 8.0
- Eclipse Java SE + WindowBuilder
- Maven Project
- MVC + DAO Pattern

## 課程目標

本專案示範：

- MySQL 連線
- DAO 模式（介面 + 實作）
- **資料表關聯查詢（JOIN）**
- Java Swing 互動介面
- **列印表單**：JTextArea 顯示收據並用 `JTextArea.print()` 列印
- **Apache POI 套版**：程式產生格式化 Excel 收據（.xlsx）

## 資料夾

```text
src/main/java
├── model           資料模型（POJO + TableModel）
├── dao             DAO 介面
├── dao/impl        DAO 實作（JDBC，含 JOIN 查詢）
├── service         業務邏輯介面
├── service/impl    業務邏輯實作
├── controller      控制層
├── util            工具（DBUtil 資料庫連線）
├── exception       自訂例外（OrderException）
└── view            Swing 介面（LoginFrame、OrderingFrame）
```

## 功能

- 管理員**註冊 / 登入**（帳號 / 密碼 / 姓名）
- 互動式點餐：點選餐點按鈕加入明細，可調整數量
- **外帶 / 內用 分頁**：內用為 8 張桌位總覽，點某桌進入該桌點餐（各桌獨立購物車）
- 結帳：儲存訂單與訂單明細到 MySQL
- 歷史訂單查詢（**JOIN users 顯示結帳人**、**JOIN menu_items 顯示餐點名稱**）
- **收據預覽**：結帳後右側 JTextArea 顯示等寬文字收據
- **列印收據**：呼叫 `JTextArea.print()` 帶出系統列印對話框
- **匯出 Excel 收據**：用 Apache POI 產生格式化 `.xlsx`（套版，含標題／明細／合計）

## 資料表關聯

```text
users       1 ──── ∞   orders    1 ──── ∞   order_items   ∞ ──── 1   menu_items
(管理員)              (訂單主表)              (訂單明細)              (餐點)
```

重點 JOIN 查詢（在 `dao/impl/OrderDaoImpl.java`）：

- 訂單清單 `JOIN users` → 帶出結帳人姓名
- 訂單明細 `JOIN menu_items` → 帶出餐點名稱

## MySQL 設定

連線設定在：

```text
src/main/java/util/DBUtil.java
```

目前設定：

```text
url=jdbc:mysql://localhost:3306/ordering_system
user=root
password=1234
```

完整 SQL 檔：

```text
src/main/resources/sql/ordering_system_mysql.sql
```

匯入資料庫（含 4 張表、預設菜單與示範帳號）：

```bat
mysql -u root -p1234 < src\main\resources\sql\ordering_system_mysql.sql
```

或直接雙擊：

```text
import_mysql_windows.bat
```

## 示範帳號

```text
帳號：admin
密碼：admin
```

## Eclipse 匯入方式

1. Eclipse 選擇 `File -> Import`
2. 選擇 `Maven -> Existing Maven Projects`
3. 選擇本專案資料夾
4. 等 Maven 下載 `mysql-connector-j`
5. 執行：

```text
src/main/java/view/LoginFrame.java
```

## WindowBuilder

主要 JFrame：

```text
src/main/java/view/LoginFrame.java       登入頁（程式進入點）
src/main/java/view/RegisterFrame.java    註冊視窗（由登入頁「註冊」按鈕開啟）
src/main/java/view/OrderingFrame.java    點餐主介面（外帶 / 內用 分頁）
src/main/java/view/OrderingPanel.java    可重用點餐面板（外帶與內用各桌共用）
src/main/java/view/DineInPanel.java      內用：8 張桌位總覽
```

右鍵選：

```text
Open With -> WindowBuilder Editor
```

## 打包執行

```bat
mvn clean package
java -jar target\OrderingSystem-1.0.0.jar
```

或直接雙擊：

```text
run_windows.bat
```

## 收據：列印與匯出 Excel

點餐主介面右側為收據區，操作流程：

1. 點選餐點 → 結帳後，收據自動顯示於右側 **JTextArea**
2. 「**列印收據**」：呼叫 `JTextArea.print()`，帶出系統列印對話框可直接列印
3. 「**匯出 Excel 收據**」：選擇存檔位置後，由 Apache POI 產生格式化 `.xlsx`

收據 Excel 產生邏輯在：

```text
src/main/java/util/ReceiptUtil.java
```

呼叫鏈：`OrderingFrame` → `OrderController` → `OrderServiceImpl` → `ReceiptUtil`（POI）。

## 相依套件（pom.xml）

```text
mysql-connector-j 8.3.0   MySQL JDBC 連線
poi-ooxml 5.2.5           Apache POI，產生 Excel 收據（套版）
commons-compress 1.26.1   POI 5.2.5 執行時所需（顯式釘版，見下方說明）
```

> **為何顯式釘版 commons-compress？**
> POI 5.2.5 的字節碼需要 `ZipArchiveOutputStream.putArchiveEntry(ZipArchiveEntry)` 這個精確方法簽名，
> 但 Maven 預設透過 POI 傳遞拉到的 commons-compress 1.21 並沒有此簽名，
> 會在匯出 Excel 時報 `NoSuchMethodError: putArchiveEntry`。
> 因此 pom.xml 顯式釘版至 1.26.1 以確保執行時正常，避免課堂展示時翻車。
