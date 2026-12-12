
package com.yomato.controller;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.yomato.dao.UserDAO;
import com.yomato.daoimpl.UserDAOImpl;
import com.yomato.model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null &&
                session.getAttribute("loggedInUser") instanceof User) {

            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.getRequestDispatcher("/Login.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        email = email == null ? "" : email.trim().toLowerCase();

        request.setAttribute("email", email);

        if (email.isEmpty() || password == null ||
                password.isEmpty()) {

            showError(request, response,
                    "Please enter your email and password.");
            return;
        }

        if (email.length() > 150 || password.length() > 72) {

            showError(request, response,
                    "Invalid email or password.");
            return;
        }

        try {

            // Find user using existing DAO
            User user = userDAO.getUserByEmail(email);

            // Check whether account exists and password matches
            if (user == null ||
                    !verifyPassword(password, user.getPasswordHash())) {

                showError(request, response,
                        "Invalid email or password.");
                return;
            }

            // Check account status
            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {

                showError(request, response,
                        "Your account is not active. Please contact support.");
                return;
            }

            // Create a fresh session after successful authentication
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession newSession = request.getSession(true);

            // This exact attribute is required by AddToCartServlet
            newSession.setAttribute("loggedInUser", user);

            // Redirect to Home page
            response.sendRedirect(
                    request.getContextPath() + "/home"
            );

        } catch (Exception e) {

            log("Login error.", e);

            showError(request, response,
                    "Unable to login right now. Please try again.");
        }
    }

    private boolean verifyPassword(String enteredPassword,
                                   String storedPasswordHash)
            throws Exception {

        if (storedPasswordHash == null) {
            return false;
        }

        String[] parts = storedPasswordHash.split("\\$");

        if (parts.length != 4 || !"PBKDF2".equals(parts[0])) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        // Reject malformed or unreasonable stored parameters
        if (iterations < 10000 || iterations > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

        if (salt.length < 8 || salt.length > 64 ||
                expectedHash.length != 32) {
            return false;
        }

        PBEKeySpec spec = new PBEKeySpec(
                enteredPassword.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash =
                    factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } finally {

            spec.clearPassword();
        }
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response,
                           String message)
            throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher("/Login.jsp")
               .forward(request, response);
    }
}
