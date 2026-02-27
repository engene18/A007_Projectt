package com.amkcrm.dao;

import com.amkcrm.Database;
import com.amkcrm.models.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // Добавление заказа
    public static void addOrder(Order order) {
        String sql = "INSERT INTO orders (client_id, object_address, facade_area, needs_montage, needs_insulation, installment) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, order.getClientId());
            stmt.setString(2, order.getObjectAddress());
            stmt.setDouble(3, order.getFacadeArea());
            stmt.setBoolean(4, order.isNeedsMontage());
            stmt.setBoolean(5, order.isNeedsInsulation());
            stmt.setBoolean(6, order.isInstallment());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Получение всех заказов
    public static List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Order(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getString("object_address"),
                        rs.getDouble("facade_area"),
                        rs.getBoolean("needs_montage"),
                        rs.getBoolean("needs_insulation"),
                        rs.getBoolean("installment"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Получение заказов по клиенту
    public static List<Order> getOrdersByClientId(int clientId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE client_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new Order(
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getString("object_address"),
                        rs.getDouble("facade_area"),
                        rs.getBoolean("needs_montage"),
                        rs.getBoolean("needs_insulation"),
                        rs.getBoolean("installment"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Обновление заказа
    public static void updateOrder(Order order) {
        String sql = "UPDATE orders SET client_id = ?, object_address = ?, facade_area = ?, needs_montage = ?, needs_insulation = ?, installment = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, order.getClientId());
            stmt.setString(2, order.getObjectAddress());
            stmt.setDouble(3, order.getFacadeArea());
            stmt.setBoolean(4, order.isNeedsMontage());
            stmt.setBoolean(5, order.isNeedsInsulation());
            stmt.setBoolean(6, order.isInstallment());
            stmt.setInt(7, order.getId());
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Удаление заказа
    public static void deleteOrder(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}