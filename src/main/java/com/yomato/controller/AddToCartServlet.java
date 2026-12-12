
package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.yomato.dao.CartDAO;
import com.yomato.dao.CartItemDAO;
import com.yomato.dao.MenuItemDAO;

import com.yomato.daoimpl.CartDAOImpl;
import com.yomato.daoimpl.CartItemDAOImpl;
import com.yomato.daoimpl.MenuItemDAOImpl;

import com.yomato.model.User;
import com.yomato.model.Cart;
import com.yomato.model.CartItem;
import com.yomato.model.MenuItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-to-cart")
public class AddToCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private MenuItemDAO menuItemDAO;

    @Override
    public void init() throws ServletException {
        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        menuItemDAO = new MenuItemDAOImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                request.getContextPath() + "/Login.jsp"
            );
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        int restaurantId;
        int itemId;
        int quantity;

        try {
            restaurantId = Integer.parseInt(
                request.getParameter("restaurantId")
            );

            itemId = Integer.parseInt(
                request.getParameter("itemId")
            );

            quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

            if (restaurantId <= 0 || itemId <= 0 ||
                quantity < 1 || quantity > 20) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid item or quantity."
            );
            return;
        }

        try {

            MenuItem item = menuItemDAO.getMenuItemById(itemId);

            if (item == null ||
                item.getRestaurantId() != restaurantId ||
                !"AVAILABLE".equalsIgnoreCase(
                    item.getAvailabilityStatus())) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "This food item is not available."
                );
                return;
            }

            Cart cart = cartDAO.getCartByUserId(user.getUserId());

            int cartId;

            if (cart == null) {
                cartId = cartDAO.createCart(user.getUserId());
            } else {
                cartId = cart.getCartId();

                // Ensure all items in the cart belong to the same restaurant.
                List<CartItem> existingItems =
                    cartItemDAO.getCartItemsByCartId(cartId);

                for (CartItem existing : existingItems) {
                    MenuItem existingMenuItem =
                        menuItemDAO.getMenuItemById(existing.getItemId());

                    if (existingMenuItem != null &&
                        existingMenuItem.getRestaurantId() != restaurantId) {

                        session.setAttribute(
                            "cartMessage",
                            "Your cart contains items from another restaurant. Please clear your cart first."
                        );
                        response.sendRedirect(
                            request.getContextPath() +
                            "/menu?restaurantId=" + restaurantId
                        );
                        return;
                    }
                }
            }

            CartItem cartItem = new CartItem();

            cartItem.setCartId(cartId);
            cartItem.setItemId(itemId);
            cartItem.setQuantity(quantity);
            cartItem.setUnitPrice(item.getPrice());

            boolean added = cartItemDAO.addCartItem(cartItem);

            if (added) {
                session.setAttribute(
                    "cartMessage",
                    "Item added to your cart successfully!"
                );
            } else {
                session.setAttribute(
                    "cartMessage",
                    "Unable to add item to your cart."
                );
            }

            response.sendRedirect(
                request.getContextPath() +
                "/menu?restaurantId=" + restaurantId
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to add item to cart.", e
            );
        }
    }
}
