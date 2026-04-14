package com.miniproject.servlet;

import com.miniproject.dao.DashboardDao;
import com.miniproject.dao.SaleDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardDao dashboardDao = new DashboardDao();
    private final SaleDao saleDao = new SaleDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("stats", dashboardDao.fetchStats(5));
            request.setAttribute("recentSales", saleDao.listRecentSales(8));
        } catch (SQLException ex) {
            throw new ServletException("Unable to load dashboard data.", ex);
        }

        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
