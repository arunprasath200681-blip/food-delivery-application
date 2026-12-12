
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

    String fullName =
        request.getAttribute("fullName") == null
        ? ""
        : (String) request.getAttribute("fullName");

    String email =
        request.getAttribute("email") == null
        ? ""
        : (String) request.getAttribute("email");

    String phone =
        request.getAttribute("phone") == null
        ? ""
        : (String) request.getAttribute("phone");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Create Account | Yomato</title>

    <link rel="stylesheet" href="<%= contextPath %>/css/register.css">
    <link rel="stylesheet" href="<%= contextPath %>/css/theme.css">

</head>

<body>

<header class="navbar">

    <a href="<%= contextPath %>/home" class="logo">
        Yomato
    </a>

    <nav>
        <a href="<%= contextPath %>/home">Home</a>
        <a href="<%= contextPath %>/Login.jsp">Login</a>
    </nav>

</header>

<main class="register-container">

    <section class="register-card">

        <div class="register-heading">

            <span class="welcome-label">WELCOME TO YOMATO</span>

            <h1>Create Your Account</h1>

            <p>
                Sign up and enjoy delicious food delivered to your door.
            </p>

        </div>

        <% if (errorMessage != null) { %>

            <div class="error-message">
                <%= escapeHtml(errorMessage) %>
            </div>

        <% } %>

        <form id="registerForm"
              action="<%= contextPath %>/register"
              method="post"
              novalidate>

            <div class="form-group">

                <label for="fullName">Full Name</label>

                <input type="text"
                       id="fullName"
                       name="fullName"
                       placeholder="Enter your full name"
                       value="<%= escapeHtml(fullName) %>"
                       maxlength="100"
                       autocomplete="name"
                       required>

                <small class="field-error" id="nameError"></small>

            </div>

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

                <label for="phone">Phone Number</label>

                <input type="tel"
                       id="phone"
                       name="phone"
                       placeholder="Enter your phone number"
                       value="<%= escapeHtml(phone) %>"
                       maxlength="20"
                       autocomplete="tel"
                       required>

                <small class="field-error" id="phoneError"></small>

            </div>

            <div class="form-group">

                <label for="password">Password</label>

                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Create a password"
                       minlength="8"
                       maxlength="72"
                       autocomplete="new-password"
                       required>

                <small class="field-hint">
                    Minimum 8 characters, including uppercase,
                    lowercase and a number.
                </small>

                <small class="field-error" id="passwordError"></small>

            </div>

            <div class="form-group">

                <label for="confirmPassword">Confirm Password</label>

                <input type="password"
                       id="confirmPassword"
                       name="confirmPassword"
                       placeholder="Re-enter your password"
                       minlength="8"
                       maxlength="72"
                       autocomplete="new-password"
                       required>

                <small class="field-error" id="confirmPasswordError"></small>

            </div>

            <button type="submit" class="register-button">
                Create Account
            </button>

        </form>

        <div class="login-link">

            <p>
                Already have an account?
                <a href="<%= contextPath %>/Login.jsp">
                    Login
                </a>
            </p>

        </div>

    </section>

</main>

<footer class="footer">

    <p>&copy; 2026 Yomato. All rights reserved.</p>

</footer>

<script src="<%= contextPath %>/js/register.js"></script>

</body>
</html>
