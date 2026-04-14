package com.miniproject.service;

import com.miniproject.model.ActionResult;
import com.miniproject.util.DbUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SaleService {

    public ActionResult processSale(int productId, int quantity) {
        if (quantity <= 0) {
            return ActionResult.failure("Quantity must be greater than zero.");
        }

        try (Connection connection = DbUtil.getConnection()) {
            connection.setAutoCommit(false);

            try {
                ProductSnapshot product = fetchProductForUpdate(connection, productId);

                if (product == null) {
                    connection.rollback();
                    return ActionResult.failure("Selected product does not exist.");
                }

                if (quantity > product.stock) {
                    connection.rollback();
                    return ActionResult.failure("Insufficient stock. Available quantity: " + product.stock + ".");
                }

                BigDecimal totalAmount = product.price
                        .multiply(BigDecimal.valueOf(quantity))
                        .setScale(2, RoundingMode.HALF_UP);

                updateStock(connection, productId, quantity);
                insertSale(connection, productId, quantity, product.price, totalAmount);

                connection.commit();

                return ActionResult.success(
                        "Sale completed for " + product.name + ". Bill amount: INR " + totalAmount + "."
                );
            } catch (SQLException ex) {
                connection.rollback();
                return ActionResult.failure("Server error while processing sale. Please try again.");
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            return ActionResult.failure("Database connection error. Check MySQL configuration.");
        }
    }

    private ProductSnapshot fetchProductForUpdate(Connection connection, int productId) throws SQLException {
        String sql = "SELECT name, price, stock FROM products WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                ProductSnapshot product = new ProductSnapshot();
                product.name = resultSet.getString("name");
                product.price = resultSet.getBigDecimal("price");
                product.stock = resultSet.getInt("stock");
                return product;
            }
        }
    }

    private void updateStock(Connection connection, int productId, int quantity) throws SQLException {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.executeUpdate();
        }
    }

    private void insertSale(
            Connection connection,
            int productId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal totalAmount
    ) throws SQLException {
        String sql = "INSERT INTO sales (product_id, quantity, unit_price, total_amount) VALUES (?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.setInt(2, quantity);
            statement.setBigDecimal(3, unitPrice);
            statement.setBigDecimal(4, totalAmount);
            statement.executeUpdate();
        }
    }

    private static final class ProductSnapshot {
        private String name;
        private BigDecimal price;
        private int stock;
    }
}
