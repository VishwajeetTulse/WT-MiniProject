<%@ page import="com.miniproject.model.ActionResult" %>
<%@ page import="com.miniproject.model.Product" %>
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
    ActionResult result = (ActionResult) request.getAttribute("result");
    String query = (String) request.getAttribute("query");

    if (products == null) {
        products = Collections.emptyList();
    }
    if (query == null) {
        query = "";
    }

    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Mini Project - Products</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%= contextPath %>/assets/styles.css">
</head>
<body>
<div class="shape shape-a"></div>
<div class="shape shape-b"></div>

<main class="layout">
    <header class="header">
        <p class="label">Mini Project</p>
        <h1>Product Management</h1>
        <p class="muted">Add products and maintain inventory stock.</p>
    </header>

    <nav class="nav-pills">
        <a href="<%= contextPath %>/dashboard">Dashboard</a>
        <a class="active" href="<%= contextPath %>/products">Products</a>
        <a href="<%= contextPath %>/sales">Sales</a>
    </nav>

    <% if (result != null) { %>
        <p class="notice <%= result.isSuccess() ? "notice-success" : "notice-error" %>"><%= result.getMessage() %></p>
    <% } %>

    <section class="card">
        <div class="section-head">
            <h2>Search Products</h2>
        </div>
        <form method="get" action="<%= contextPath %>/products" class="form-inline">
            <input type="text" name="q" value="<%= esc(query) %>" placeholder="Search by name or category">
            <button type="submit">Search</button>
        </form>
    </section>

    <section class="card">
        <div class="section-head">
            <h2>Add Product</h2>
        </div>

        <form method="post" action="<%= contextPath %>/products" class="form-grid js-product-form">
            <input type="hidden" name="action" value="add">

            <label>
                Product Name
                <input type="text" name="name" required>
            </label>

            <label>
                Category
                <input type="text" name="category" required>
            </label>

            <label>
                Unit Price
                <input type="text" name="price" data-positive-decimal required>
            </label>

            <label>
                Opening Stock
                <input type="number" name="stock" min="0" required>
            </label>

            <button type="submit">Add Product</button>
        </form>
    </section>

    <section class="card">
        <div class="section-head">
            <h2>Product List</h2>
        </div>

        <% if (products.isEmpty()) { %>
            <p class="muted">No products found. Add your first product above.</p>
        <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Category</th>
                        <th>Price</th>
                        <th>Current Stock</th>
                        <th>Update Stock</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% for (Product product : products) { %>
                        <tr>
                            <td><%= product.getId() %></td>
                            <td><%= esc(product.getName()) %></td>
                            <td><%= esc(product.getCategory()) %></td>
                            <td>INR <%= product.getPrice() %></td>
                            <td><%= product.getStock() %></td>
                            <td>
                                <form method="post" action="<%= contextPath %>/products" class="inline-form">
                                    <input type="hidden" name="action" value="restock">
                                    <input type="hidden" name="productId" value="<%= product.getId() %>">
                                    <input type="number" name="newStock" min="0" value="<%= product.getStock() %>" required>
                                    <button type="submit">Save</button>
                                </form>
                            </td>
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
