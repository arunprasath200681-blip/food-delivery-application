
package com.yomato.controller;

import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.yomato.dao.UserDAO;
import com.yomato.daoimpl.UserDAOImpl;
import com.yomato.model.User;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/Register.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim().toLowerCase();
        phone = phone == null ? "" : phone.trim();

        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);

        // Check empty fields
        if (fullName.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password == null
                || confirmPassword == null) {

            showError(request, response,
                    "Please fill in all the fields.");
            return;
        }

        // Validate name
        if (fullName.length() < 3 || fullName.length() > 100) {

            showError(request, response,
                    "Name must contain between 3 and 100 characters.");
            return;
        }

        // Validate email
        if (email.length() > 150 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            showError(request, response,
                    "Please enter a valid email address.");
            return;
        }

        // Validate phone
        String phoneDigits = phone.replaceAll("\\D", "");

        if (phone.length() > 20 ||
                phoneDigits.length() < 10 ||
                phoneDigits.length() > 15) {

            showError(request, response,
                    "Please enter a valid phone number.");
            return;
        }

        // Validate password
        if (password.length() < 8 || password.length() > 72
                || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$")) {

            showError(request, response,
                    "Password must contain at least 8 characters, "
                    + "including uppercase, lowercase and a number.");
            return;
        }

        // Confirm password
        if (!password.equals(confirmPassword)) {

            showError(request, response,
                    "Passwords do not match.");
            return;
        }

        try {

            // Check whether email already exists
            User existingUser = userDAO.getUserByEmail(email);

            if (existingUser != null) {

                showError(request, response,
                        "This email address is already registered.");
                return;
            }

            // Create user
            User user = new User();

            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);

            // Store hashed password
            user.setPasswordHash(hashPassword(password));

            // Default customer account
            user.setRole("CUSTOMER");
            user.setStatus("ACTIVE");

            boolean registered = userDAO.registerUser(user);

            if (registered) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/Login.jsp?registered=1"
                );

            } else {

                showError(request, response,
                        "Registration failed. Please try again.");
            }

        } catch (SQLException e) {

            // SQLState class 23 represents integrity constraint errors.
            if (e.getSQLState() != null &&
                    e.getSQLState().startsWith("23")) {

                showError(request, response,
                        "This email or phone number may already be registered.");

            } else {

                log("Database error during registration.", e);

                showError(request, response,
                        "Unable to complete registration right now. "
                        + "Please try again.");
            }

        } catch (Exception e) {

            log("Error while creating password hash.", e);

            showError(request, response,
                    "Unable to complete registration right now. "
                    + "Please try again.");
        }
    }

    private String hashPassword(String password) throws Exception {

        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "PBKDF2$"
                    + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } finally {

            spec.clearPassword();
        }
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response,
                           String message)
            throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher("/Register.jsp")
               .forward(request, response);
    }
}
