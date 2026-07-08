package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL 連線工具。
 * 連線設定請依實際環境修改。
 */
public class DBUtil {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/ordering_system"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Taipei"
            + "&characterEncoding=utf8"
            + "&createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("找不到 MySQL JDBC Driver，請確認 Maven 已下載 mysql-connector-j", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
