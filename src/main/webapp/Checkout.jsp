<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.yomato.model.CartItem" %>
<%@ page import="com.yomato.model.MenuItem" %>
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

    Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
    List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
    Map<Integer, MenuItem> menuItems = (Map<Integer, MenuItem>) request.getAttribute("menuItems");
    List<UserAddress> addresses = (List<UserAddress>) request.getAttribute("addresses");

    BigDecimal subtotal = (BigDecimal) request.getAttribute("subtotal");
    BigDecimal deliveryFee = (BigDecimal) request.getAttribute("deliveryFee");
    BigDecimal tax = (BigDecimal) request.getAttribute("tax");
    BigDecimal totalAmount = (BigDecimal) request.getAttribute("totalAmount");

    String checkoutError = (String) session.getAttribute("checkoutError");
    session.removeAttribute("checkoutError");

    boolean hasAddresses = addresses != null && !addresses.isEmpty();
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout | Yomato</title>
    <link rel="stylesheet" href="<%= contextPath %>/css/checkout.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>
<body>

<header class="navbar">
    <a href="<%= contextPath %>/home" class="logo">Yomato<span>.</span></a>
    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/cart">My Cart</a>
        <a href="<%= contextPath %>/addresses">Addresses</a>
        <a href="<%= contextPath %>/orders">My Orders</a>
        <% if (loggedInUser != null) { %>
            <span class="nav-user-pill">Hi, <%= escapeHtml(loggedInUser.getFullName()) %></span>
            <a href="<%= contextPath %>/logout">Logout</a>
        <% } %>
    </nav>
</header>

<main class="checkout-container">

    <div class="page-heading">
        <div>
            <p class="small-heading">FINAL STEP</p>
            <h1>Checkout</h1>
            <p class="heading-description">Select your delivery address and payment method to place your order.</p>
        </div>
        <a href="<%= contextPath %>/cart" class="back-link">&larr; Back to Cart</a>
    </div>

    <% if (checkoutError != null) { %>
        <div class="alert-error"><%= escapeHtml(checkoutError) %></div>
    <% } %>

    <form action="<%= contextPath %>/checkout" method="post" class="checkout-layout">

        <div class="checkout-steps">

            <section class="checkout-card">
                <div class="card-header">
                    <h2>1. Delivery Address</h2>
                    <a href="<%= contextPath %>/addresses" class="manage-link">+ Manage Addresses</a>
                </div>

                <% if (!hasAddresses) { %>
                    <div class="empty-address-box">
                        <p>You don't have any saved delivery addresses yet.</p>
                        <a href="<%= contextPath %>/addresses" class="btn-secondary">Add Delivery Address</a>
                    </div>
                <% } else { %>
                    <div class="address-options">
                        <% for (int i = 0; i < addresses.size(); i++) {
                            UserAddress addr = addresses.get(i);
                            boolean checked = addr.isDefault() || i == 0;
                        %>
                            <label class="option-card">
                                <input type="radio"
                                       name="addressId"
                                       value="<%= addr.getAddressId() %>"
                                       <%= checked ? "checked" : "" %>
                                       required>
                                <div>
                                    <div class="option-title">
                                        <span><%= escapeHtml(addr.getAddressType()) %></span>
                                        <% if (addr.isDefault()) { %>
                                            <span class="default-tag">Default</span>
                                        <% } %>
                                    </div>
                                    <p class="option-sub">
                                        <%= escapeHtml(addr.getFullAddress()) %><br>
                                        <%= escapeHtml(addr.getCity()) %>, <%= escapeHtml(addr.getState()) %> - <%= escapeHtml(addr.getPincode()) %>
                                    </p>
                                </div>
                            </label>
                        <% } %>
                    </div>
                <% } %>
            </section>

            <section class="checkout-card">
                <div class="card-header">
                    <h2>2. Payment Method</h2>
                </div>

                <div class="payment-options">
                    <label class="option-card">
                        <input type="radio" name="paymentMethod" value="UPI" checked required>
                        <div>
                            <div class="option-title">UPI (GPay / PhonePe / Paytm)</div>
                            <p class="option-sub">Instant payment with zero convenience fee.</p>
                        </div>
                    </label>

                    <label class="option-card">
                        <input type="radio" name="paymentMethod" value="CARD" required>
                        <div>
                            <div class="option-title">Credit / Debit Card</div>
                            <p class="option-sub">Pay securely using Visa, Mastercard, or RuPay.</p>
                        </div>
                    </label>

                    <label class="option-card">
                        <input type="radio" name="paymentMethod" value="COD" required>
                        <div>
                            <div class="option-title">Cash on Delivery</div>
                            <p class="option-sub">Pay in cash or UPI when your order arrives.</p>
                        </div>
                    </label>
                </div>
            </section>

        </div>

        <aside class="summary-card">
            <h2>Order Summary</h2>
            <% if (restaurant != null) { %>
                <p class="restaurant-badge"><%= escapeHtml(restaurant.getRestaurantName()) %></p>
            <% } %>

            <div class="summary-items">
                <% if (cartItems != null && menuItems != null) {
                    for (CartItem item : cartItems) {
                        MenuItem food = menuItems.get(item.getItemId());
                        BigDecimal lineTotal = food.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                %>
                    <div class="summary-item-row">
                        <span class="summary-item-name">
                            <%= item.getQuantity() %> &times; <%= escapeHtml(food.getItemName()) %>
                        </span>
                        <strong>&#8377;<%= lineTotal.toPlainString() %></strong>
                    </div>
                <% } } %>
            </div>

            <div class="summary-row">
                <span>Subtotal</span>
                <span>&#8377;<%= subtotal.toPlainString() %></span>
            </div>

            <div class="summary-row">
                <span>Delivery Fee</span>
                <% if (deliveryFee.compareTo(BigDecimal.ZERO) == 0) { %>
                    <span class="free-tag">FREE</span>
                <% } else { %>
                    <span>&#8377;<%= deliveryFee.toPlainString() %></span>
                <% } %>
            </div>

            <div class="summary-row">
                <span>GST (5%)</span>
                <span>&#8377;<%= tax.toPlainString() %></span>
            </div>

            <div class="summary-divider"></div>

            <div class="summary-total">
                <span>Total</span>
                <span>&#8377;<%= totalAmount.toPlainString() %></span>
            </div>

            <button type="submit"
                    class="place-order-button"
                    <%= hasAddresses ? "" : "disabled" %>>
                <%= hasAddresses ? "Place Order" : "Add an Address to Order" %>
            </button>
        </aside>

    </form>

</main>

<footer>
    <p>&copy; 2026 Yomato. All rights reserved.</p>
</footer>

</body>
</html>
