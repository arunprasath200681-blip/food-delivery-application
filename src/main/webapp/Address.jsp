
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.yomato.model.UserAddress" %>
<%@ page import="com.yomato.model.User" %>

<%
    String contextPath = request.getContextPath();
    User loggedInUser = (User) session.getAttribute("loggedInUser");

    List<UserAddress> addresses =
        (List<UserAddress>) request.getAttribute("addresses");

    String addressMessage =
        (String) session.getAttribute("addressMessage");
    session.removeAttribute("addressMessage");

    String addressError =
        (String) session.getAttribute("addressError");
    session.removeAttribute("addressError");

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

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Delivery Addresses | Yomato</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/address.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">
</head>

<body>

<header class="navbar">

    <a href="<%= contextPath %>/home" class="logo">
        Yomato<span>.</span>
    </a>

    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/cart">My Cart</a>
        <a href="<%= contextPath %>/addresses" class="active">Addresses</a>
        <a href="<%= contextPath %>/orders">My Orders</a>
        <% if (loggedInUser != null) { %>
            <span class="nav-user-pill">Hi, <%= escapeHtml.apply(loggedInUser.getFullName()) %></span>
            <a href="<%= contextPath %>/logout">Logout</a>
        <% } %>
    </nav>

</header>

<main class="address-container">

    <div class="page-heading">

        <div>
            <p class="small-heading">DELIVERY DETAILS</p>

            <h1>My Addresses</h1>

            <p>
                Manage your saved delivery locations.
            </p>
        </div>

        <a href="<%= contextPath %>/cart"
           class="back-link">
            ← Back to Cart
        </a>

    </div>

    <% if (addressMessage != null) { %>

        <div class="address-message">
            <%= escapeHtml.apply(addressMessage) %>
        </div>

    <% } %>

    <% if (addressError != null) { %>

        <div class="alert-error">
            <%= escapeHtml.apply(addressError) %>
        </div>

    <% } %>

    <div class="address-layout">

        <!-- SAVED ADDRESSES -->

        <section class="saved-addresses">

            <div class="section-heading">
                <h2>Saved Addresses</h2>

                <span>
                    <%= addresses == null ? 0 : addresses.size() %>
                    address(es)
                </span>
            </div>

            <% if (addresses == null || addresses.isEmpty()) { %>

                <div class="empty-address">
                    <div class="empty-icon">📍</div>

                    <h3>No addresses saved</h3>

                    <p>
                        Add your delivery address to continue.
                    </p>
                </div>

            <% } else { %>

                <% for (UserAddress address : addresses) { %>

                    <article class="address-card">

                        <div class="address-card-header">

                            <div class="address-type">
                                <span>📍</span>

                                <h3>
                                    <%= escapeHtml.apply(
                                        address.getAddressType()
                                    ) %>
                                </h3>
                            </div>

                            <% if (address.isDefault()) { %>

                                <span class="default-badge">
                                    Default Address
                                </span>

                            <% } %>

                        </div>

                        <div class="address-details">

                            <p>
                                <%= escapeHtml.apply(
                                    address.getFullAddress()
                                ) %>
                            </p>

                            <p>
                                <%= escapeHtml.apply(address.getCity()) %>,
                                <%= escapeHtml.apply(address.getState()) %>
                            </p>

                            <p>
                                Pincode:
                                <%= escapeHtml.apply(address.getPincode()) %>
                            </p>

                        </div>

                        <% if (!address.isDefault()) { %>

                            <form action="<%= contextPath %>/addresses"
                                  method="post"
                                  class="default-form">

                                <input type="hidden"
                                       name="action"
                                       value="default">

                                <input type="hidden"
                                       name="addressId"
                                       value="<%= address.getAddressId() %>">

                                <button type="submit">
                                    Set as Default
                                </button>

                            </form>

                        <% } %>

                    </article>

                <% } %>

            <% } %>

        </section>

        <!-- ADD NEW ADDRESS -->

        <section class="add-address-section">

            <h2>Add New Address</h2>

            <p class="form-description">
                Enter your delivery location details.
            </p>

            <form action="<%= contextPath %>/addresses"
                  method="post"
                  id="addressForm">

                <input type="hidden"
                       name="action"
                       value="add">

                <div class="form-group">

                    <label for="addressType">
                        Address Type
                    </label>

                    <select id="addressType"
                            name="addressType"
                            required>

                        <option value="">Select address type</option>
                        <option value="Home">Home</option>
                        <option value="Work">Work</option>
                        <option value="Other">Other</option>

                    </select>

                </div>

                <div class="form-group">

                    <label for="fullAddress">
                        Full Address
                    </label>

                    <textarea id="fullAddress"
                              name="fullAddress"
                              rows="4"
                              maxlength="500"
                              placeholder="House number, street, area..."
                              required></textarea>

                </div>

                <div class="form-group">

                    <label for="city">City</label>

                    <input type="text"
                           id="city"
                           name="city"
                           maxlength="100"
                           placeholder="Enter your city"
                           required>

                </div>

                <div class="form-group">

                    <label for="state">State</label>

                    <input type="text"
                           id="state"
                           name="state"
                           maxlength="100"
                           placeholder="Enter your state"
                           required>

                </div>

                <div class="form-group">

                    <label for="pincode">Pincode</label>

                    <input type="text"
                           id="pincode"
                           name="pincode"
                           maxlength="6"
                           inputmode="numeric"
                           placeholder="6-digit pincode"
                           required>

                </div>

                <button type="submit" class="save-button">
                    Save Address
                </button>

            </form>

        </section>

    </div>

</main>

<script src="<%= contextPath %>/js/address.js"></script>

</body>
</html>
