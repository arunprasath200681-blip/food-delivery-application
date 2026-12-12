<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.yomato.model.Order" %>
<%@ page import="com.yomato.model.Payment" %>
<%@ page import="com.yomato.model.Restaurant" %>
<%@ page import="com.yomato.model.User" %>

<%!
    public String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    String contextPath = request.getContextPath();
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    List<Order> orders = (List<Order>) request.getAttribute("orders");
    Map<Integer, Restaurant> restaurants = (Map<Integer, Restaurant>) request.getAttribute("restaurants");
    Map<Integer, Payment> payments = (Map<Integer, Payment>) request.getAttribute("payments");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Orders | Yomato</title>
    <link rel="stylesheet" href="<%= contextPath %>/css/orders.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>
<body>

<header class="navbar">
    <a href="<%= contextPath %>/home" class="logo">Yomato<span>.</span></a>
    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/cart">My Cart</a>
        <a href="<%= contextPath %>/addresses">Addresses</a>
        <a href="<%= contextPath %>/orders" class="active">My Orders</a>
        <% if (loggedInUser != null) { %>
            <span class="nav-user-pill">Hi, <%= escapeHtml(loggedInUser.getFullName()) %></span>
            <a href="<%= contextPath %>/logout">Logout</a>
        <% } %>
    </nav>
</header>

<main class="orders-container">

    <div class="page-heading">
        <div>
            <p class="small-heading">ORDER HISTORY</p>
            <h1>My Orders</h1>
            <p class="heading-description">Track your current orders and view past deliveries.</p>
        </div>
        <a href="<%= contextPath %>/home" class="back-link">Explore Restaurants</a>
    </div>

    <% if (orders == null || orders.isEmpty()) { %>
        <section class="empty-orders">
            <div style="font-size: 48px;">🍽️</div>
            <h2>No orders yet</h2>
            <p>Looks like you haven't placed any orders yet. Explore top restaurants near you!</p>
            <a href="<%= contextPath %>/home" class="view-details-btn">Browse Restaurants</a>
        </section>
    <% } else { %>
        <div class="orders-list">
            <% for (Order order : orders) {
                Restaurant rest = restaurants != null ? restaurants.get(order.getRestaurantId()) : null;
                Payment payment = payments != null ? payments.get(order.getOrderId()) : null;
                String statusClass = "status-" + (order.getOrderStatus() != null ? order.getOrderStatus().toLowerCase() : "placed");
            %>
                <article class="order-card">
                    <div class="order-meta">
                        <h3>
                            Order #<%= order.getOrderId() %>
                            <% if (rest != null) { %>
                                &mdash; <%= escapeHtml(rest.getRestaurantName()) %>
                            <% } %>
                        </h3>
                        <p class="order-sub">
                            Placed on <%= order.getCreatedAt() != null ? order.getCreatedAt().toString() : "" %>
                            <% if (payment != null) { %>
                                &bull; <%= escapeHtml(payment.getPaymentMethod()) %> (<%= escapeHtml(payment.getPaymentStatus()) %>)
                            <% } %>
                        </p>
                    </div>

                    <div class="order-right">
                        <span class="status-badge <%= statusClass %>">
                            <%= escapeHtml(order.getOrderStatus()) %>
                        </span>
                        <span class="order-amount">&#8377;<%= order.getTotalAmount().toPlainString() %></span>
                        <a href="<%= contextPath %>/orders?orderId=<%= order.getOrderId() %>" class="view-details-btn">
                            View Details
                        </a>
                    </div>
                </article>
            <% } %>
        </div>
    <% } %>

</main>

<footer>
    <p>&copy; 2026 Yomato. All rights reserved.</p>
</footer>

</body>
</html>
