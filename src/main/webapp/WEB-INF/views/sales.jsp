<%@ page import="com.miniproject.model.ActionResult" %>
<%@ page import="com.miniproject.model.Product" %>
<%@ page import="com.miniproject.model.SaleRecord" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%!
    private String esc(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>
<%
    List<Product> products = (List<Product>) request.getAttribute("products");
    List<SaleRecord> recentSales = (List<SaleRecord>) request.getAttribute("recentSales");
    ActionResult result = (ActionResult) request.getAttribute("result");
    String selectedProductId = String.valueOf(request.getAttribute("selectedProductId"));
    String enteredQuantity = String.valueOf(request.getAttribute("enteredQuantity"));

    if (products == null) {
        products = Collections.emptyList();
    }
    if (recentSales == null) {
        recentSales = Collections.emptyList();
    }
    if ("null".equals(selectedProductId)) {
        selectedProductId = "";
    }
    if ("null".equals(enteredQuantity)) {
        enteredQuantity = "";
    }

    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Mini Project - Sales</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%= contextPath %>/assets/styles.css">
</head>
<body>
<div class="shape shape-a"></div>
<div class="shape shape-b"></div>

<main class="layout">
    <header class="header">
        <p class="label">Mini Project</p>
        <h1>Sales Transactions</h1>
        <p class="muted">Generate sales bills with stock validation business logic.</p>
    </header>

    <nav class="nav-pills">
        <a href="<%= contextPath %>/dashboard">Dashboard</a>
        <a href="<%= contextPath %>/products">Products</a>
        <a class="active" href="<%= contextPath %>/sales">Sales</a>
    </nav>

    <% if (result != null) { %>
        <p class="notice <%= result.isSuccess() ? "notice-success" : "notice-error" %>"><%= result.getMessage() %></p>
    <% } %>

    <section class="card">
        <div class="section-head">
            <h2>Create Sale</h2>
        </div>

        <form method="post" action="<%= contextPath %>/sales" class="form-grid js-sale-form">
            <label>
                Product
                <select name="productId" required>
                    <option value="">Select product</option>
                    <% for (Product product : products) { %>
                        <option value="<%= product.getId() %>" <%= String.valueOf(product.getId()).equals(selectedProductId) ? "selected" : "" %>>
                            <%= esc(product.getName()) %> | INR <%= product.getPrice() %> | Stock: <%= product.getStock() %>
                        </option>
                    <% } %>
                </select>
            </label>

            <label>
                Quantity
                <input type="number" name="quantity" min="1" value="<%= esc(enteredQuantity) %>" required>
            </label>

            <button type="submit">Process Sale</button>
        </form>
    </section>

    <section class="card">
        <div class="section-head">
            <h2>Recent Sales</h2>
        </div>

        <% if (recentSales.isEmpty()) { %>
            <p class="muted">No sales found yet.</p>
        <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Product</th>
                        <th>Quantity</th>
                        <th>Unit Price</th>
                        <th>Total</th>
                        <th>Time</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% for (SaleRecord sale : recentSales) { %>
                        <tr>
                            <td><%= sale.getId() %></td>
                            <td><%= esc(sale.getProductName()) %></td>
                            <td><%= sale.getQuantity() %></td>
                            <td>INR <%= sale.getUnitPrice() %></td>
                            <td>INR <%= sale.getTotalAmount() %></td>
                            <td><%= sale.getSaleTime() %></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } %>
    </section>
</main>

<script src="<%= contextPath %>/assets/app.js"></script>
</body>
</html>
