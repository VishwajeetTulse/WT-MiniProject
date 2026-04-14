package com.miniproject.dao;

import com.miniproject.model.SaleRecord;
import com.miniproject.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SaleDao {

    public List<SaleRecord> listRecentSales(int limit) throws SQLException {
        List<SaleRecord> sales = new ArrayList<>();

        String sql = "SELECT s.id, p.name, s.quantity, s.unit_price, s.total_amount, s.sale_time " +
                "FROM sales s INNER JOIN products p ON p.id = s.product_id " +
                "ORDER BY s.sale_time DESC LIMIT ?";

        try (Connection connection = DbUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, Math.max(limit, 1));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    SaleRecord record = new SaleRecord();
                    record.setId(resultSet.getInt("id"));
                    record.setProductName(resultSet.getString("name"));
                    record.setQuantity(resultSet.getInt("quantity"));
                    record.setUnitPrice(resultSet.getBigDecimal("unit_price"));
                    record.setTotalAmount(resultSet.getBigDecimal("total_amount"));
                    record.setSaleTime(resultSet.getTimestamp("sale_time"));
                    sales.add(record);
                }
            }
        }

        return sales;
    }
}
