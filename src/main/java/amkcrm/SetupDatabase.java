package com.amkcrm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Одноразовый скрипт для настройки MySQL.
 * Запусти ОДИН раз, потом можно удалить.
 */
public class SetupDatabase {

    public static void main(String[] args) {
        // Подключаемся с пустым паролем (после --initialize-insecure)
        String url = "jdbc:mysql://localhost:3306";
        String user = "root";
        String password = ""; // пустой пароль после инициализации

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();

            System.out.println("connected to MySQL!");

            // 1. Включаем привилегии и меняем пароль root
            stmt.executeUpdate("FLUSH PRIVILEGES");
            stmt.executeUpdate("ALTER USER 'root'@'localhost' IDENTIFIED BY 'Amk12345'");
            System.out.println("password changed to Amk12345");

            // 2. Создаём базу данных
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS amk_crm");
            stmt.executeUpdate("USE amk_crm");
            System.out.println("database amk_crm created");

            // 3. Создаём таблицу clients
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS clients (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  name VARCHAR(255) NOT NULL," +
                "  phone VARCHAR(50)," +
                "  address VARCHAR(255)," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            System.out.println("table 'clients' created");

            // 4. Создаём таблицу orders с FK на clients
            stmt.executeUpdate("DROP TABLE IF EXISTS orders");
            stmt.executeUpdate(
                "CREATE TABLE orders (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  client_id INT NOT NULL," +
                "  object_address VARCHAR(255) NOT NULL," +
                "  facade_area DOUBLE NOT NULL," +
                "  needs_montage BOOLEAN DEFAULT FALSE," +
                "  needs_insulation BOOLEAN DEFAULT FALSE," +
                "  installment BOOLEAN DEFAULT FALSE," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE" +
                ")"
            );
            System.out.println("table 'orders' created");

            System.out.println("\n=== ALL DONE! Now run AMK CRM ===");

            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
