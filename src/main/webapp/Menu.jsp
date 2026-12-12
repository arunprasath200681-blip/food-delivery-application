
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List"%>
<%@ page import="java.util.Map"%>
<%@ page import="com.yomato.model.Restaurant"%>
<%@ page import="com.yomato.model.MenuCategory"%>
<%@ page import="com.yomato.model.MenuItem"%>
<%@ page import="com.yomato.model.User"%>

<%!
    public String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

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

    List<MenuCategory> categories =
        (List<MenuCategory>) request.getAttribute("categories");

    Map<Integer, List<MenuItem>> categoryItems =
        (Map<Integer, List<MenuItem>>) request.getAttribute("categoryItems");

    if (restaurant == null || categories == null || categoryItems == null) {
        response.sendError(500, "Menu information is unavailable.");
        return;
    }

    String contextPath = request.getContextPath();
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    String cartMessage =
        (String) session.getAttribute("cartMessage");

    session.removeAttribute("cartMessage");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>
        <%= escapeHtml(restaurant.getRestaurantName()) %> Menu | Yomato
    </title>

    <link rel="stylesheet" type="text/css" href="<%= contextPath %>/css/menu.css">
    <link rel="stylesheet" type="text/css" href="<%= contextPath %>/css/theme.css">

</head>

<body>

    <header class="navbar">

        <a href="<%= contextPath %>/home" class="logo">
            Yomato<span>.</span>
        </a>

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

        <a class="back-link"
           href="<%= contextPath %>/restaurant?id=<%= restaurant.getRestaurantId() %>">

            &#8592; Back to Restaurant

        </a>

        <% if (cartMessage != null) { %>

            <div class="cart-message">

                <%= escapeHtml(cartMessage) %>

                <a href="<%= contextPath %>/cart"
                   class="view-cart-link">

                    View Cart &#8594;

                </a>

            </div>

        <% } %>

        <section class="restaurant-heading">

            <div class="heading-content">

                <span class="heading-label">
                    WELCOME TO YOMATO
                </span>

                <h1>
                    <%= escapeHtml(restaurant.getRestaurantName()) %>
                </h1>

                <p>
                    <%= escapeHtml(restaurant.getDescription()) %>
                </p>

                <div class="restaurant-meta">

                    <span>
                        &#9733; <%= restaurant.getRating() %>
                    </span>

                    <span>
                        <%= escapeHtml(restaurant.getDeliveryTime()) %>
                    </span>

                    <span>
                        <%= escapeHtml(restaurant.getCity()) %>
                    </span>

                </div>

            </div>

        </section>

        <section class="menu-section">

            <div class="menu-heading">

                <div>

                    <span class="section-label">
                        FRESH AND DELICIOUS
                    </span>

                    <h2>Explore Our Menu</h2>

                    <p>
                        Choose your favourite food and enjoy!
                    </p>

                </div>

                <input type="text"
                       id="menuSearch"
                       placeholder="Search food items...">

            </div>

            <% if (categories.isEmpty()) { %>

                <div class="empty-message">
                    No menu categories available.
                </div>

            <% } else { %>

                <div class="category-navigation">

                    <button type="button"
                            class="category-button active"
                            data-category="all">

                        All Items

                    </button>

                    <% for (MenuCategory category : categories) { %>

                        <button type="button"
                                class="category-button"
                                data-category="category-<%= category.getCategoryId() %>">

                            <%= escapeHtml(category.getCategoryName()) %>

                        </button>

                    <% } %>

                </div>

                <% for (MenuCategory category : categories) {

                    List<MenuItem> items =
                        categoryItems.get(category.getCategoryId());

                    if (items == null || items.isEmpty()) {
                        continue;
                    }

                %>

                    <div class="category-section"
                         data-section="category-<%= category.getCategoryId() %>">

                        <h3>
                            <%= escapeHtml(category.getCategoryName()) %>
                        </h3>

                        <div class="food-grid">

                            <% for (MenuItem item : items) { %>

                                <article class="food-card">

                                    <% if (item.getImageUrl() != null &&
                                           !item.getImageUrl().trim().isEmpty()) { %>

                                        <img class="food-image"
                                             src="<%= escapeHtml(item.getImageUrl()) %>"
                                             alt="<%= escapeHtml(item.getItemName()) %>">

                                    <% } else { %>

                                        <div class="food-placeholder">
                                            Yomato
                                        </div>

                                    <% } %>

                                    <div class="food-info">

                                        <h4>
                                            <%= escapeHtml(item.getItemName()) %>
                                        </h4>

                                        <p class="food-description">
                                            <%= escapeHtml(item.getDescription()) %>
                                        </p>

                                        <div class="food-bottom">

                                            <strong class="price">
                                                &#8377;
                                                <%= item.getPrice().toPlainString() %>
                                            </strong>

                                            <span class="available">
                                                Available
                                            </span>

                                        </div>

                                        <form action="<%= contextPath %>/add-to-cart"
                                              method="post"
                                              class="add-cart-form">

                                            <input type="hidden"
                                                   name="restaurantId"
                                                   value="<%= restaurant.getRestaurantId() %>">

                                            <input type="hidden"
                                                   name="itemId"
                                                   value="<%= item.getItemId() %>">

                                            <label>
                                                Quantity

                                                <input type="number"
                                                       name="quantity"
                                                       value="1"
                                                       min="1"
                                                       max="20"
                                                       required>
                                            </label>

                                            <button type="submit"
                                                    class="add-cart-button">

                                                + Add to Cart

                                            </button>

                                        </form>

                                    </div>

                                </article>

                            <% } %>

                        </div>

                    </div>

                <% } %>

                <div id="noResults"
                     class="empty-message"
                     hidden>

                    No matching food items found.

                </div>

            <% } %>

        </section>

    </main>

    <footer class="footer">

        <p>
            &copy; 2026 Yomato. All rights reserved.
        </p>

    </footer>

    <script src="<%= contextPath %>/js/menu.js"></script>

</body>
</html>
