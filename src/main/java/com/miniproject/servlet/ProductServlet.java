package com.miniproject.servlet;

import com.miniproject.dao.ProductDao;
import com.miniproject.model.ActionResult;
import com.miniproject.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private final ProductDao productDao = new ProductDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String query = safeTrim(request.getParameter("q"));

        try {
            request.setAttribute("products", productDao.listProducts(query));
        } catch (SQLException ex) {
            throw new ServletException("Unable to fetch products.", ex);
        }

        request.setAttribute("query", query);
        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = safeTrim(request.getParameter("action"));
        ActionResult result;

        try {
            if ("add".equalsIgnoreCase(action)) {
                result = handleAddProduct(request);
            } else if ("restock".equalsIgnoreCase(action)) {
                result = handleRestock(request);
            } else {
                result = ActionResult.failure("Unknown product operation requested.");
            }
        } catch (SQLException ex) {
            result = ActionResult.failure("Database error while saving product data.");
        }

        request.setAttribute("result", result);
        doGet(request, response);
    }

    private ActionResult handleAddProduct(HttpServletRequest request) throws SQLException {
        String name = safeTrim(request.getParameter("name"));
        String category = safeTrim(request.getParameter("category"));
        String priceText = safeTrim(request.getParameter("price"));
        String stockText = safeTrim(request.getParameter("stock"));

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            return ActionResult.failure("All product fields are required.");
        }

        BigDecimal price = parseDecimal(priceText);
        Integer stock = parseInteger(stockText);

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return ActionResult.failure("Price must be a valid value greater than zero.");
        }

        if (stock == null || stock < 0) {
            return ActionResult.failure("Stock must be a valid non-negative integer.");
        }

        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price.setScale(2, RoundingMode.HALF_UP));
        product.setStock(stock);

        boolean saved = productDao.addProduct(product);
        if (saved) {
            return ActionResult.success("Product added successfully.");
        }
        return ActionResult.failure("Could not add product. Try again.");
    }

    private ActionResult handleRestock(HttpServletRequest request) throws SQLException {
        Integer productId = parseInteger(safeTrim(request.getParameter("productId")));
        Integer newStock = parseInteger(safeTrim(request.getParameter("newStock")));

        if (productId == null || newStock == null || newStock < 0) {
            return ActionResult.failure("Invalid restock request.");
        }

        boolean updated = productDao.updateStock(productId, newStock);
        if (updated) {
            return ActionResult.success("Stock updated successfully.");
        }
        return ActionResult.failure("Could not update stock. Product may not exist.");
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

    private BigDecimal parseDecimal(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
