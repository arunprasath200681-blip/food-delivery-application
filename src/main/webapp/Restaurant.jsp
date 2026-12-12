<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
    Restaurant restaurant =
        (Restaurant) request.getAttribute("restaurant");

    if (restaurant == null) {
        response.sendError(404, "Restaurant not found.");
        return;
    }

    User loggedInUser = (User) session.getAttribute("loggedInUser");
    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title><%= escapeHtml(restaurant.getRestaurantName()) %> | Yomato</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/restaurant.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>

<body>

<header class="navbar">
    <a href="<%= contextPath %>/home" class="logo">Yomato<span>.</span></a>

    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/cart">🛒 My Cart</a>
        <a href="<%= contextPath %>/addresses">My Addresses</a>
        <% if (loggedInUser != null) { %>
            <a href="<%= contextPath %>/orders">My Orders</a>
            <span class="nav-user-pill">Hi, <%= escapeHtml(loggedInUser.getFullName()) %></span>
            <a href="<%= contextPath %>/logout">Logout</a>
        <% } else { %>
            <a href="<%= contextPath %>/Login.jsp">Login</a>
            <a href="<%= contextPath %>/Register.jsp" class="nav-cta">Register</a>
        <% } %>
    </nav>
</header>

<main class="container">

    <a href="<%= contextPath %>/home" class="back-link">
        &#8592; Back to Restaurants
    </a>

    <section class="restaurant-card">

        <% if (restaurant.getImageUrl() != null &&
               !restaurant.getImageUrl().trim().isEmpty()) { %>

            <img
                src="<%= escapeHtml(restaurant.getImageUrl()) %>"
                alt="<%= escapeHtml(restaurant.getRestaurantName()) %>"
                class="restaurant-image">

        <% } else { %>

            <div class="image-placeholder">
                <span>Yomato</span>
            </div>

        <% } %>

        <div class="restaurant-info">

            <span class="status">OPEN</span>

            <h1><%= escapeHtml(restaurant.getRestaurantName()) %></h1>

            <p class="description">
                <%= restaurant.getDescription() == null
                    ? "Welcome to our restaurant."
                    : escapeHtml(restaurant.getDescription()) %>
            </p>

            <div class="details">

                <div class="detail-item">
                    <span>Rating</span>
                    <strong>
                        &#9733; <%= restaurant.getRating() %>
                    </strong>
                </div>

                <div class="detail-item">
                    <span>Delivery Time</span>
                    <strong>
                        <%= restaurant.getDeliveryTime() == null
                            ? "Not available"
                            : escapeHtml(restaurant.getDeliveryTime()) %>
                    </strong>
                </div>

                <div class="detail-item">
                    <span>Location</span>
                    <strong>
                        <%= escapeHtml(restaurant.getCity()) %>
                    </strong>
                </div>

            </div>

            <p class="address">
                <strong>Address:</strong>
                <%= escapeHtml(restaurant.getAddress()) %>
            </p>

            <a class="menu-button"
               href="<%= contextPath %>/menu?restaurantId=<%= restaurant.getRestaurantId() %>">
                Explore Menu
            </a>

        </div>

    </section>

</main>

<footer>
    <p>&copy; 2026 Yomato. All rights reserved.</p>
</footer>

<script src="<%= contextPath %>/js/restaurant.js"></script>

</body>
</html>