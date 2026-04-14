package com.miniproject.servlet;

import com.miniproject.dao.ProductDao;
import com.miniproject.dao.SaleDao;
import com.miniproject.model.ActionResult;
import com.miniproject.service.SaleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/sales")
public class SaleServlet extends HttpServlet {

    private final ProductDao productDao = new ProductDao();
    private final SaleDao saleDao = new SaleDao();
    private final SaleService saleService = new SaleService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("products", productDao.listProductOptions());
            request.setAttribute("recentSales", saleDao.listRecentSales(12));
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sales data.", ex);
        }

        if (request.getAttribute("selectedProductId") == null) {
            request.setAttribute("selectedProductId", "");
        }
        if (request.getAttribute("enteredQuantity") == null) {
            request.setAttribute("enteredQuantity", "");
        }

        request.getRequestDispatcher("/WEB-INF/views/sales.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String productIdText = safeTrim(request.getParameter("productId"));
        String quantityText = safeTrim(request.getParameter("quantity"));

        request.setAttribute("selectedProductId", productIdText);
        request.setAttribute("enteredQuantity", quantityText);

        ActionResult result = handleSale(productIdText, quantityText);
        request.setAttribute("result", result);
        doGet(request, response);
    }

    private ActionResult handleSale(String productIdText, String quantityText) {
        if (productIdText.isEmpty() || quantityText.isEmpty()) {
            return ActionResult.failure("Product and quantity are required.");
        }

        Integer productId = parseInteger(productIdText);
        Integer quantity = parseInteger(quantityText);

        if (productId == null || quantity == null) {
            return ActionResult.failure("Quantity must be a valid integer value.");
        }

        return saleService.processSale(productId, quantity);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
