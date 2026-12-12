<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.yomato.model.Order" %>
<%@ page import="com.yomato.model.OrderItem" %>
<%@ page import="com.yomato.model.Payment" %>
<%@ page import="com.yomato.model.Restaurant" %>
<%@ page import="com.yomato.model.User" %>
<%@ page import="com.yomato.model.UserAddress" %>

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

    Order order = (Order) request.getAttribute("order");
    List<OrderItem> orderItems = (List<OrderItem>) request.getAttribute("orderItems");
    Payment payment = (Payment) request.getAttribute("payment");
    Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
    UserAddress address = (UserAddress) request.getAttribute("address");

    boolean placed = "1".equals(request.getParameter("placed"));
    String orderMessage = (String) session.getAttribute("orderMessage");
    session.removeAttribute("orderMessage");

    String status = order != null && order.getOrderStatus() != null ? order.getOrderStatus() : "PLACED";
    String statusClass = "status-" + status.toLowerCase();
    boolean canCancel = "PLACED".equalsIgnoreCase(status) || "CONFIRMED".equalsIgnoreCase(status);
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Order #<%= order.getOrderId() %> | Yomato</title>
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
            <p class="small-heading">ORDER DETAILS</p>
            <h1>Order #<%= order.getOrderId() %></h1>
            <p class="heading-description">
                <% if (restaurant != null) { %>
                    From <strong><%= escapeHtml(restaurant.getRestaurantName()) %></strong>
                <% } %>
            </p>
        </div>
        <a href="<%= contextPath %>/orders" class="back-link">&larr; All Orders</a>
    </div>

    <% if (placed) { %>
        <div class="alert-success">
            🎉 Your order #<%= order.getOrderId() %> has been placed successfully! Thank you for ordering with Yomato.
        </div>
    <% } %>

    <% if (orderMessage != null) { %>
        <div class="alert-success"><%= escapeHtml(orderMessage) %></div>
    <% } %>

    <div class="details-grid">

        <div>
            <section class="detail-card">
                <h2>Items Ordered</h2>
                <table class="item-table">
                    <thead>
                        <tr>
                            <th>Item</th>
                            <th>Qty</th>
                            <th>Unit Price</th>
                            <th>Subtotal</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (orderItems != null) {
                            for (OrderItem item : orderItems) { %>
                            <tr>
                                <td><strong><%= escapeHtml(item.getItemName()) %></strong></td>
                                <td><%= item.getQuantity() %></td>
                                <td>&#8377;<%= item.getUnitPrice().toPlainString() %></td>
                                <td><strong>&#8377;<%= item.getSubtotal().toPlainString() %></strong></td>
                            </tr>
                        <% } } %>
                    </tbody>
                </table>
            </section>

            <% if (address != null) { %>
                <section class="detail-card">
                    <h2>Delivery Address</h2>
                    <p><strong><%= escapeHtml(address.getAddressType()) %></strong></p>
                    <p style="color: var(--text-muted); margin-top: 6px;">
                        <%= escapeHtml(address.getFullAddress()) %><br>
                        <%= escapeHtml(address.getCity()) %>, <%= escapeHtml(address.getState()) %> - <%= escapeHtml(address.getPincode()) %>
                    </p>
                </section>
            <% } %>
        </div>

        <aside class="detail-card">
            <h2>Summary &amp; Payment</h2>

            <div class="info-row">
                <span>Order Status</span>
                <span class="status-badge <%= statusClass %>"><%= escapeHtml(status) %></span>
            </div>

            <% if (payment != null) { %>
                <div class="info-row">
                    <span>Payment Method</span>
                    <strong><%= escapeHtml(payment.getPaymentMethod()) %></strong>
                </div>
                <div class="info-row">
                    <span>Payment Status</span>
                    <strong><%= escapeHtml(payment.getPaymentStatus()) %></strong>
                </div>
                <div class="info-row">
                    <span>Transaction ID</span>
                    <strong><%= escapeHtml(payment.getTransactionId()) %></strong>
                </div>
            <% } %>

            <div style="height: 1px; background: var(--border-light); margin: 14px 0;"></div>

            <div class="info-row">
                <span>Subtotal</span>
                <span>&#8377;<%= order.getSubtotal().toPlainString() %></span>
            </div>
            <div class="info-row">
                <span>Delivery Fee</span>
                <span>&#8377;<%= order.getDeliveryFee().toPlainString() %></span>
            </div>
            <div class="info-row">
                <span>GST (5%)</span>
                <span>&#8377;<%= order.getTax().toPlainString() %></span>
            </div>

            <div class="info-row total-row">
                <span>Total Paid</span>
                <span>&#8377;<%= order.getTotalAmount().toPlainString() %></span>
            </div>

            <% if (canCancel) { %>
                <form action="<%= contextPath %>/orders" method="post"
                      onsubmit="return confirm('Are you sure you want to cancel this order?');">
                    <input type="hidden" name="action" value="cancel">
                    <input type="hidden" name="orderId" value="<%= order.getOrderId() %>">
                    <button type="submit" class="cancel-btn">Cancel Order</button>
                </form>
            <% } %>
        </aside>

    </div>

</main>

<footer>
    <p>&copy; 2026 Yomato. All rights reserved.</p>
</footer>

</body>
</html>
