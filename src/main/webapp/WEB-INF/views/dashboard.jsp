<%@ page import="com.miniproject.model.DashboardStats" %>
<%@ page import="com.miniproject.model.SaleRecord" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    List<SaleRecord> recentSales = (List<SaleRecord>) request.getAttribute("recentSales");

    if (stats == null) {
        stats = new DashboardStats();
    }
    if (recentSales == null) {
        recentSales = Collections.emptyList();
    }

    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
    <title>Mini Project - Dashboard</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<%= contextPath %>/assets/styles.css">
</head>
<body>
<div class="shape shape-a"></div>
<div class="shape shape-b"></div>

<main class="layout">
    <header class="header">
        <p class="label">Mini Project</p>
        <h1>RetailFlow Business Portal</h1>
        <p class="muted">Dynamic web app for product inventory and sales transactions.</p>
    </header>

    <nav class="nav-pills">
        <a class="active" href="<%= contextPath %>/dashboard">Dashboard</a>
        <a href="<%= contextPath %>/products">Products</a>
        <a href="<%= contextPath %>/sales">Sales</a>
    </nav>

    <section class="cards">
        <article class="card metric-card">
            <h3>Total Products</h3>
            <p><%= stats.getProductCount() %></p>
        </article>
        <article class="card metric-card">
            <h3>Total Stock Units</h3>
            <p><%= stats.getTotalStockUnits() %></p>
        </article>
        <article class="card metric-card">
            <h3>Low Stock Items</h3>
            <p><%= stats.getLowStockCount() %></p>
        </article>
        <article class="card metric-card">
            <h3>Today Revenue</h3>
            <p>INR <%= stats.getTodayRevenue() %></p>
        </article>
    </section>

    <section class="card">
        <div class="section-head">
            <h2>Recent Sales</h2>
            <a class="link-btn" href="<%= contextPath %>/sales">Go to Sales Entry</a>
        </div>

        <% if (recentSales.isEmpty()) { %>
            <p class="muted">No sales recorded yet. Create a sale from the Sales page.</p>
        <% } else { %>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Sale ID</th>
                        <th>Product</th>
                        <th>Qty</th>
                        <th>Unit Price</th>
                        <th>Total Amount</th>
                        <th>Time</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% for (SaleRecord sale : recentSales) { %>
                        <tr>
                            <td><%= sale.getId() %></td>
                            <td><%= sale.getProductName() %></td>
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
