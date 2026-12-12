
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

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
    String contextPath = request.getContextPath();

    String errorMessage =
        (String) request.getAttribute("errorMessage");

    String email =
        request.getAttribute("email") == null
        ? ""
        : (String) request.getAttribute("email");

    boolean registered =
        "1".equals(request.getParameter("registered"));
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Login | Yomato</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/login.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">

</head>

<body>

<header class="navbar">

    <a href="<%= contextPath %>/home" class="logo">
        Yomato
    </a>

    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/Register.jsp">Register</a>
    </nav>

</header>

<main class="login-container">

    <section class="login-card">

        <div class="login-heading">

            <span class="welcome-label">WELCOME BACK</span>

            <h1>Login to Yomato</h1>

            <p>
                Login to order your favourite food.
            </p>

        </div>

        <% if (registered) { %>

            <div class="success-message">
                Registration successful! Please login with your account.
            </div>

        <% } %>

        <% if (errorMessage != null) { %>

            <div class="error-message">
                <%= escapeHtml(errorMessage) %>
            </div>

        <% } %>

        <form id="loginForm"
              action="<%= contextPath %>/login"
              method="post"
              novalidate>

            <div class="form-group">

                <label for="email">Email Address</label>

                <input type="email"
                       id="email"
                       name="email"
                       placeholder="Enter your email address"
                       value="<%= escapeHtml(email) %>"
                       maxlength="150"
                       autocomplete="email"
                       required>

                <small class="field-error" id="emailError"></small>

            </div>

            <div class="form-group">

                <label for="password">Password</label>

                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Enter your password"
                       maxlength="72"
                       autocomplete="current-password"
                       required>

                <small class="field-error" id="passwordError"></small>

            </div>

            <button type="submit" class="login-button">
                Login
            </button>

        </form>

        <div class="register-link">

            <p>
                Don't have an account?

                <a href="<%= contextPath %>/Register.jsp">
                    Create Account
                </a>
            </p>

        </div>

    </section>

</main>

<footer class="footer">

    <p>&copy; 2026 Yomato. All rights reserved.</p>

</footer>

<script src="<%= contextPath %>/js/login.js"></script>

</body>
</html>
