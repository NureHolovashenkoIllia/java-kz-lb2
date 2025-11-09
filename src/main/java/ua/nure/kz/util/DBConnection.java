package ua.nure.kz.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DBConnection {

    private static final Logger logger = LogManager.getLogger(DBConnection.class);
    private static final String URL = "jdbc:mysql://localhost:3306/lb2db?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "12345678";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("MySQL JDBC Driver завантажено.");
        } catch (ClassNotFoundException e) {
            logger.fatal("Не знайдено MySQL JDBC Driver.", e);
            throw new RuntimeException("Не знайдено JDBC Driver", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            logger.debug("З'єднання успішно отримано.");
            return connection;
        } catch (SQLException e) {
            logger.error("Помилка при отриманні з'єднання з БД.", e);
            throw e;
        }
    }

    public static void close(Connection con) {
        if (con != null) {
            try {
                con.close();
                logger.debug("З'єднання закрито.");
            } catch (SQLException e) {
                logger.error("Помилка при закритті з'єднання.", e);
            }
        }
    }
}