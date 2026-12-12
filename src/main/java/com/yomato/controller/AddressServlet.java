
package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.yomato.dao.UserAddressDAO;
import com.yomato.daoimpl.UserAddressDAOImpl;
import com.yomato.model.User;
import com.yomato.model.UserAddress;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/addresses")
public class AddressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserAddressDAO addressDAO;

    @Override
    public void init() throws ServletException {
        addressDAO = new UserAddressDAOImpl();
    }

    private User getLoggedInUser(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                request.getContextPath() + "/Login.jsp"
            );

            return null;
        }

        return (User) session.getAttribute("loggedInUser");
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request, response);

        if (user == null) {
            return;
        }

        try {
            List<UserAddress> addresses =
                addressDAO.getAddressesByUserId(user.getUserId());

            request.setAttribute("addresses", addresses);

            request.getRequestDispatcher("/Address.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to load delivery addresses.", e
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User user = getLoggedInUser(request, response);

        if (user == null) {
            return;
        }

        String action = request.getParameter("action");
        String redirectTarget = "checkout".equals(request.getParameter("redirect"))
            ? "/checkout"
            : "/addresses";

        try {

            if ("add".equals(action)) {

                addAddress(request, user);

            } else if ("default".equals(action)) {

                setDefaultAddress(request, user);

            } else {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid address action."
                );
                return;
            }

            response.sendRedirect(request.getContextPath() + redirectTarget);

        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("addressError", e.getMessage());
            response.sendRedirect(request.getContextPath() + redirectTarget);
        } catch (SQLException e) {
            throw new ServletException(
                "Unable to process delivery address.", e
            );
        }
    }

    private void addAddress(HttpServletRequest request, User user)
            throws SQLException {

        String addressType = request.getParameter("addressType");
        String fullAddress = request.getParameter("fullAddress");
        String city = request.getParameter("city");
        String state = request.getParameter("state");
        String pincode = request.getParameter("pincode");

        if (addressType == null ||
            fullAddress == null ||
            city == null ||
            state == null ||
            pincode == null) {

            throw new IllegalArgumentException("Please fill all fields.");
        }

        addressType = addressType.trim();
        fullAddress = fullAddress.trim();
        city = city.trim();
        state = state.trim();
        pincode = pincode.trim();

        if (!addressType.equals("Home") &&
            !addressType.equals("Work") &&
            !addressType.equals("Other")) {

            throw new IllegalArgumentException(
                "Please select a valid address type."
            );
        }

        if (fullAddress.isEmpty() ||
            city.isEmpty() ||
            state.isEmpty() ||
            !pincode.matches("[0-9]{6}")) {

            throw new IllegalArgumentException(
                "Please enter valid address details and a 6-digit pincode."
            );
        }

        List<UserAddress> existingAddresses =
            addressDAO.getAddressesByUserId(user.getUserId());

        UserAddress address = new UserAddress();

        address.setUserId(user.getUserId());
        address.setAddressType(addressType);
        address.setFullAddress(fullAddress);
        address.setCity(city);
        address.setState(state);
        address.setPincode(pincode);

        // Automatically make the first saved address the default.
        address.setDefault(existingAddresses.isEmpty());

        boolean added = addressDAO.addAddress(address);

        HttpSession session = request.getSession();

        if (added) {
            session.setAttribute(
                "addressMessage",
                "Delivery address added successfully."
            );
        } else {
            session.setAttribute(
                "addressMessage",
                "Unable to add delivery address."
            );
        }
    }

    private void setDefaultAddress(HttpServletRequest request, User user)
            throws SQLException {

        int addressId;

        try {
            addressId = Integer.parseInt(
                request.getParameter("addressId")
            );

            if (addressId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid address.");
        }

        // This method checks that the address belongs to this user.
        UserAddress address = addressDAO.getAddressById(
            addressId,
            user.getUserId()
        );

        HttpSession session = request.getSession();

        if (address == null) {
            session.setAttribute(
                "addressMessage",
                "Address not found."
            );
            return;
        }

        boolean updated = addressDAO.setDefaultAddress(
            addressId,
            user.getUserId()
        );

        session.setAttribute(
            "addressMessage",
            updated
                ? "Default delivery address updated."
                : "Unable to update default address."
        );
    }
}
