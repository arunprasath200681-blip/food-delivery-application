
package com.yomato.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yomato.dao.CartDAO;
import com.yomato.dao.CartItemDAO;
import com.yomato.dao.MenuItemDAO;
import com.yomato.daoimpl.CartDAOImpl;
import com.yomato.daoimpl.CartItemDAOImpl;
import com.yomato.daoimpl.MenuItemDAOImpl;
import com.yomato.model.Cart;
import com.yomato.model.CartItem;
import com.yomato.model.MenuItem;
import com.yomato.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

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
    protected void doGet(HttpServletRequest request,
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

        try {
            Cart cart = cartDAO.getCartByUserId(user.getUserId());

            List<CartItem> cartItems;
            Map<Integer, MenuItem> menuItems = new HashMap<>();

            BigDecimal subtotal = BigDecimal.ZERO;

            if (cart == null) {
                cartItems = java.util.Collections.emptyList();
            } else {
                cartItems = cartItemDAO.getCartItemsByCartId(
                    cart.getCartId()
                );

                for (CartItem cartItem : cartItems) {

                    MenuItem menuItem = menuItemDAO.getMenuItemById(
                        cartItem.getItemId()
                    );

                    if (menuItem != null) {
                        menuItems.put(cartItem.getItemId(), menuItem);
                    }

                    BigDecimal itemTotal = cartItem.getUnitPrice()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                    subtotal = subtotal.add(itemTotal);
                }
            }

            request.setAttribute("cart", cart);
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("menuItems", menuItems);
            request.setAttribute("subtotal", subtotal);

            request.getRequestDispatcher("/Cart.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load cart.", e);
        }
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

        String action = request.getParameter("action");

        try {
            Cart cart = cartDAO.getCartByUserId(user.getUserId());

            if (cart == null) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            int cartId = cart.getCartId();

            if ("clear".equals(action)) {

                cartItemDAO.clearCart(cartId);

                session.setAttribute(
                    "cartMessage",
                    "Your cart has been cleared."
                );

            } else if ("update".equals(action) ||
                       "remove".equals(action)) {

                int cartItemId;

                try {
                    cartItemId = Integer.parseInt(
                        request.getParameter("cartItemId")
                    );
                } catch (NumberFormatException e) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid cart item."
                    );
                    return;
                }

                // Verify that this item belongs to the logged-in user's cart.
                List<CartItem> cartItems =
                    cartItemDAO.getCartItemsByCartId(cartId);

                CartItem selectedItem = null;

                for (CartItem item : cartItems) {
                    if (item.getCartItemId() == cartItemId) {
                        selectedItem = item;
                        break;
                    }
                }

                if (selectedItem == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Cart item not found."
                    );
                    return;
                }

                if ("update".equals(action)) {

                    int quantity;

                    try {
                        quantity = Integer.parseInt(
                            request.getParameter("quantity")
                        );
                    } catch (NumberFormatException e) {
                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid quantity."
                        );
                        return;
                    }

                    if (quantity < 1 || quantity > 20) {
                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Quantity must be between 1 and 20."
                        );
                        return;
                    }

                    cartItemDAO.updateQuantity(cartItemId, quantity);

                    session.setAttribute(
                        "cartMessage",
                        "Cart quantity updated successfully."
                    );

                } else {

                    cartItemDAO.removeCartItem(cartItemId, cartId);

                    session.setAttribute(
                        "cartMessage",
                        "Item removed from your cart."
                    );
                }

            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid cart action."
                );
                return;
            }

            response.sendRedirect(request.getContextPath() + "/cart");

        } catch (SQLException e) {
            throw new ServletException("Unable to update cart.", e);
        }
    }
}
