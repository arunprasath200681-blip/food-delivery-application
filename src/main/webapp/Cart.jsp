
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.yomato.model.Cart" %>
<%@ page import="com.yomato.model.CartItem" %>
<%@ page import="com.yomato.model.MenuItem" %>
<%@ page import="com.yomato.model.User" %>

<%
    String contextPath = request.getContextPath();
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    List<CartItem> cartItems =
        (List<CartItem>) request.getAttribute("cartItems");

    Map<Integer, MenuItem> menuItems =
        (Map<Integer, MenuItem>) request.getAttribute("menuItems");

    BigDecimal subtotal =
        (BigDecimal) request.getAttribute("subtotal");

    if (subtotal == null) {
        subtotal = BigDecimal.ZERO;
    }

    String cartMessage =
        (String) session.getAttribute("cartMessage");

    session.removeAttribute("cartMessage");

    int totalQuantity = 0;

    if (cartItems != null) {
        for (CartItem item : cartItems) {
            totalQuantity += item.getQuantity();
        }
    }

    // Escape values before displaying text in HTML.
    java.util.function.Function<String, String> escapeHtml = value -> {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    };
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>My Cart | Yomato</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/cart.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>

<body>

<header class="navbar">
    <a href="<%= contextPath %>/home" class="logo">Yomato<span>.</span></a>

    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/cart" class="active">My Cart</a>
        <a href="<%= contextPath %>/addresses">Addresses</a>
        <a href="<%= contextPath %>/orders">My Orders</a>
        <% if (loggedInUser != null) { %>
            <span class="nav-user-pill">Hi, <%= escapeHtml.apply(loggedInUser.getFullName()) %></span>
            <a href="<%= contextPath %>/logout">Logout</a>
        <% } %>
    </nav>
</header>

<main class="cart-container">

    <div class="page-heading">
        <div>
            <p class="small-heading">YOUR ORDER</p>
            <h1>My Cart</h1>
            <p class="heading-description">
                Review your selected food items.
            </p>
        </div>

        <a href="<%= contextPath %>/home" class="continue-link">
            ← Continue Shopping
        </a>
    </div>

    <% if (cartMessage != null) { %>
        <div class="cart-message">
            <%= escapeHtml.apply(cartMessage) %>
        </div>
    <% } %>

    <% if (cartItems == null || cartItems.isEmpty()) { %>

        <section class="empty-cart">
            <div class="empty-icon">🛒</div>
            <h2>Your cart is empty</h2>
            <p>You haven't added any food items yet.</p>

            <a href="<%= contextPath %>/home"
               class="shop-button">
                Explore Restaurants
            </a>
        </section>

    <% } else { %>

        <div class="cart-layout">

            <section class="cart-items-section">

                <div class="cart-section-heading">
                    <h2>Cart Items</h2>
                    <span><%= totalQuantity %> item(s)</span>
                </div>

                <% for (CartItem item : cartItems) {
                    MenuItem food = menuItems.get(item.getItemId());

                    BigDecimal itemTotal = item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));
                %>

                    <article class="cart-item">

                        <div class="food-image">
                            <% if (food != null &&
                                   food.getImageUrl() != null &&
                                   !food.getImageUrl().trim().isEmpty()) { %>

                                <img src="<%= escapeHtml.apply(food.getImageUrl()) %>"
                                     alt="<%= escapeHtml.apply(food.getItemName()) %>">

                            <% } else { %>
                                <div class="image-placeholder">🍽️</div>
                            <% } %>
                        </div>

                        <div class="food-details">
                            <h3>
                                <%= food == null
                                    ? "Food item unavailable"
                                    : escapeHtml.apply(food.getItemName()) %>
                            </h3>

                            <p class="unit-price">
                                ₹<%= item.getUnitPrice().toPlainString() %> each
                            </p>

                            <% if (food == null ||
                                   !"AVAILABLE".equalsIgnoreCase(
                                       food.getAvailabilityStatus())) { %>

                                <p class="unavailable">
                                    Currently unavailable
                                </p>

                            <% } %>
                        </div>

                        <div class="quantity-section">

                            <form action="<%= contextPath %>/cart"
                                  method="post"
                                  class="quantity-form">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="cartItemId"
                                       value="<%= item.getCartItemId() %>">

                                <label>Qty</label>

                                <input type="number"
                                       name="quantity"
                                       value="<%= item.getQuantity() %>"
                                       min="1"
                                       max="20"
                                       required>

                                <button type="submit"
                                        class="update-button">
                                    Update
                                </button>
                            </form>

                        </div>

                        <div class="item-total">
                            <strong>
                                ₹<%= itemTotal.toPlainString() %>
                            </strong>

                            <form action="<%= contextPath %>/cart"
                                  method="post"
                                  class="remove-form">

                                <input type="hidden"
                                       name="action"
                                       value="remove">

                                <input type="hidden"
                                       name="cartItemId"
                                       value="<%= item.getCartItemId() %>">

                                <button type="submit"
                                        class="remove-button">
                                    Remove
                                </button>
                            </form>
                        </div>

                    </article>

                <% } %>

                <form action="<%= contextPath %>/cart"
                      method="post"
                      class="clear-cart-form"
                      id="clearCartForm">

                    <input type="hidden"
                           name="action"
                           value="clear">

                    <button type="submit" class="clear-button">
                        Clear Cart
                    </button>
                </form>

            </section>

            <aside class="summary-card">

                <h2>Order Summary</h2>

                <div class="summary-row">
                    <span>Total Items</span>
                    <span><%= totalQuantity %></span>
                </div>

                <div class="summary-row">
                    <span>Subtotal</span>
                    <span>₹<%= subtotal.toPlainString() %></span>
                </div>

                <div class="summary-row">
                    <span>Delivery Fee</span>
                    <span>Calculated at checkout</span>
                </div>

                <div class="summary-divider"></div>

                <div class="summary-total">
                    <span>Subtotal</span>
                    <strong>₹<%= subtotal.toPlainString() %></strong>
                </div>

                <p class="checkout-note">
                    Delivery fee and taxes will be calculated during checkout.
                </p>

                <a href="<%= contextPath %>/checkout"
                   class="checkout-button"
                   style="display: block; text-align: center; text-decoration: none;">
                    Proceed to Checkout &rarr;
                </a>

                <a href="<%= contextPath %>/home"
                   class="continue-shopping">
                    Continue Shopping
                </a>

            </aside>

        </div>

    <% } %>

</main>

<script src="<%= contextPath %>/js/cart.js"></script>

</body>
</html>
