package com.miniproject.dao;

import com.miniproject.model.DashboardStats;
import com.miniproject.util.DbUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDao {

    public DashboardStats fetchStats(int lowStockThreshold) throws SQLException {
        DashboardStats stats = new DashboardStats();

        try (Connection connection = DbUtil.getConnection()) {
            stats.setProductCount(singleInt(connection, "SELECT COUNT(*) FROM products"));
            stats.setTotalStockUnits(singleInt(connection, "SELECT COALESCE(SUM(stock), 0) FROM products"));
            stats.setLowStockCount(singleIntWithParameter(
                    connection,
                    "SELECT COUNT(*) FROM products WHERE stock <= ?",
                    lowStockThreshold
            ));
            stats.setTodayRevenue(singleBigDecimal(
                    connection,
                    "SELECT COALESCE(SUM(total_amount), 0) FROM sales WHERE DATE(sale_time) = CURDATE()"
            ));
        }

        return stats;
    }

    private int singleInt(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }

    private int singleIntWithParameter(Connection connection, String sql, int value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
                return 0;
            }
        }
    }

    private BigDecimal singleBigDecimal(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getBigDecimal(1);
            }
            return BigDecimal.ZERO;
        }
    }
}
