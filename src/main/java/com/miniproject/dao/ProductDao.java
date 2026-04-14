package com.miniproject.dao;

import com.miniproject.model.Product;
import com.miniproject.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    public List<Product> listProducts(String query) throws SQLException {
        List<Product> products = new ArrayList<>();
        boolean hasQuery = query != null && !query.isBlank();

        StringBuilder sql = new StringBuilder("SELECT id, name, category, price, stock FROM products");
        if (hasQuery) {
            sql.append(" WHERE LOWER(name) LIKE ? OR LOWER(category) LIKE ?");
        }
        sql.append(" ORDER BY id DESC");

        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            if (hasQuery) {
                String keyword = "%" + query.trim().toLowerCase() + "%";
                statement.setString(1, keyword);
                statement.setString(2, keyword);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(mapProduct(resultSet));
                }
            }
        }

        return products;
    }

    public List<Product> listProductOptions() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, category, price, stock FROM products ORDER BY name ASC";

        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                products.add(mapProduct(resultSet));
            }
        }

        return products;
    }

    public boolean addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, category, price, stock) VALUES (?, ?, ?, ?)";

        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, product.getName());
            statement.setString(2, product.getCategory());
            statement.setBigDecimal(3, product.getPrice());
            statement.setInt(4, product.getStock());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE products SET stock = ? WHERE id = ?";

        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newStock);
            statement.setInt(2, productId);
            return statement.executeUpdate() == 1;
        }
    }

    private Product mapProduct(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getInt("id"));
        product.setName(resultSet.getString("name"));
        product.setCategory(resultSet.getString("category"));
        product.setPrice(resultSet.getBigDecimal("price"));
        product.setStock(resultSet.getInt("stock"));
        return product;
    }
}
