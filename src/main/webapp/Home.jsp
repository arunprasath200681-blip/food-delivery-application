
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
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
    List<Restaurant> restaurants =
        (List<Restaurant>) request.getAttribute("restaurants");

    User loggedInUser = (User) session.getAttribute("loggedInUser");
    String contextPath = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Yomato - Food Delivery</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/home.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>

<body>

    <header class="navbar">

        <a href="<%= contextPath %>/home" class="logo">
            Yomato<span>.</span>
        </a>

        <nav>
            <a href="<%= contextPath %>/home" class="active">Home</a>
            <a href="<%= contextPath %>/cart">🛒 My Cart</a>
            <a href="<%= contextPath %>/addresses">My Addresses</a>

            <% if (loggedInUser != null) { %>
                <a href="<%= contextPath %>/orders">My Orders</a>
                <span class="nav-user-pill">Hi, <%= escapeHtml(loggedInUser.getFullName()) %></span>
                <a href="<%= contextPath %>/logout">Logout</a>
            <% } else { %>
                <a href="<%= contextPath %>/Login.jsp">Login</a>
                <a href="<%= contextPath %>/Register.jsp" class="nav-cta">Sign Up</a>
            <% } %>
        </nav>

    </header>

    <section class="hero">

        <div class="hero-content">

            <h1>Delicious Food, Delivered To You</h1>

            <p>
                Discover the best restaurants and order your favourite food.
            </p>

            <div class="search-box">

                <input type="text"
                       id="restaurantSearch"
                       placeholder="Search restaurants...">

                <button type="button" id="searchButton">
                    Search
                </button>

            </div>

        </div>

    </section>

    <main class="restaurant-section">

        <div class="section-heading">

            <h2>Explore Restaurants</h2>

            <p>
                Choose your favourite restaurant and enjoy your meal.
            </p>

        </div>

        <% if (restaurants != null && !restaurants.isEmpty()) { %>

            <div class="restaurant-grid" id="restaurantGrid">

                <% for (Restaurant restaurant : restaurants) { %>

                    <article class="restaurant-card"
                             data-name="<%= escapeHtml(restaurant.getRestaurantName()) %>">

                        <img
                            src="<%= restaurant.getImageUrl() != null
                                ? escapeHtml(restaurant.getImageUrl())
                                : "" %>"
                            alt="<%= escapeHtml(restaurant.getRestaurantName()) %>"
                            class="restaurant-image">

                        <div class="restaurant-info">

                            <h3>
                                <%= escapeHtml(restaurant.getRestaurantName()) %>
                            </h3>

                            <p class="description">
                                <%= restaurant.getDescription() != null
                                    ? escapeHtml(restaurant.getDescription())
                                    : "" %>
                            </p>

                            <div class="restaurant-details">

                                <span>
                                    ★ <%= restaurant.getRating() %>
                                </span>

                                <span>
                                    <%= restaurant.getDeliveryTime() != null
                                        ? escapeHtml(restaurant.getDeliveryTime())
                                        : "Delivery time unavailable" %>
                                </span>

                            </div>

                            <p class="restaurant-location">
                                <%= escapeHtml(restaurant.getCity()) %>
                            </p>

                            <a class="view-button"
                               href="<%= contextPath %>/restaurant?id=<%= restaurant.getRestaurantId() %>">

                                View Restaurant

                            </a>

                        </div>

                    </article>

                <% } %>

            </div>

            <p id="noResults" class="no-results" hidden>
                No restaurants found.
            </p>

        <% } else { %>

            <div class="empty-message">

                <h3>No restaurants available right now.</h3>

                <p>Please check again later.</p>

            </div>

        <% } %>

    </main>

    <footer>
        <p>© 2026 Yomato. All rights reserved.</p>
    </footer>

    <script src="<%= contextPath %>/js/home.js"></script>

</body>
</html>
