package com.yomato.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.yomato.dao.CartDAO;
import com.yomato.dao.CartItemDAO;
import com.yomato.dao.MenuItemDAO;
import com.yomato.dao.OrderDAO;
import com.yomato.dao.OrderItemDAO;
import com.yomato.dao.PaymentDAO;
import com.yomato.dao.RestaurantDAO;
import com.yomato.dao.UserAddressDAO;
import com.yomato.daoimpl.CartDAOImpl;
import com.yomato.daoimpl.CartItemDAOImpl;
import com.yomato.daoimpl.MenuItemDAOImpl;
import com.yomato.daoimpl.OrderDAOImpl;
import com.yomato.daoimpl.OrderItemDAOImpl;
import com.yomato.daoimpl.PaymentDAOImpl;
import com.yomato.daoimpl.RestaurantDAOImpl;
import com.yomato.daoimpl.UserAddressDAOImpl;
import com.yomato.model.Cart;
import com.yomato.model.CartItem;
import com.yomato.model.MenuItem;
import com.yomato.model.Order;
import com.yomato.model.OrderItem;
import com.yomato.model.Payment;
import com.yomato.model.Restaurant;
import com.yomato.model.User;
import com.yomato.model.UserAddress;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("500.00");
    private static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("40.00");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private MenuItemDAO menuItemDAO;
    private RestaurantDAO restaurantDAO;
    private UserAddressDAO addressDAO;
    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private PaymentDAO paymentDAO;

    @Override
    public void init() throws ServletException {
        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        menuItemDAO = new MenuItemDAOImpl();
        restaurantDAO = new RestaurantDAOImpl();
        addressDAO = new UserAddressDAOImpl();
        orderDAO = new OrderDAOImpl();
        orderItemDAO = new OrderItemDAOImpl();
        paymentDAO = new PaymentDAOImpl();
    }

    private User getLoggedInUser(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(request.getContextPath() + "/Login.jsp");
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
            Cart cart = cartDAO.getCartByUserId(user.getUserId());

            if (cart == null) {
                request.getSession().setAttribute(
                    "cartMessage",
                    "Your cart is empty. Add items before checking out."
                );
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            List<CartItem> cartItems = cartItemDAO.getCartItemsByCartId(cart.getCartId());

            if (cartItems.isEmpty()) {
                request.getSession().setAttribute(
                    "cartMessage",
                    "Your cart is empty. Add items before checking out."
                );
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            Map<Integer, MenuItem> menuItems = new HashMap<>();
            Integer restaurantId = null;
            BigDecimal subtotal = BigDecimal.ZERO;

            for (CartItem cartItem : cartItems) {
                MenuItem menuItem = menuItemDAO.getMenuItemById(cartItem.getItemId());

                if (menuItem == null ||
                    !"AVAILABLE".equalsIgnoreCase(menuItem.getAvailabilityStatus())) {

                    request.getSession().setAttribute(
                        "cartMessage",
                        "One or more items in your cart are currently unavailable. Please remove them to continue."
                    );
                    response.sendRedirect(request.getContextPath() + "/cart");
                    return;
                }

                if (restaurantId == null) {
                    restaurantId = menuItem.getRestaurantId();
                } else if (restaurantId != menuItem.getRestaurantId()) {
                    request.getSession().setAttribute(
                        "cartMessage",
                        "Your cart contains items from multiple restaurants. Please clear your cart and order from one restaurant at a time."
                    );
                    response.sendRedirect(request.getContextPath() + "/cart");
                    return;
                }

                menuItems.put(cartItem.getItemId(), menuItem);

                BigDecimal lineTotal = menuItem.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
                subtotal = subtotal.add(lineTotal);
            }

            Restaurant restaurant = restaurantDAO.getRestaurantById(restaurantId);
            List<UserAddress> addresses = addressDAO.getAddressesByUserId(user.getUserId());

            BigDecimal deliveryFee = subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_DELIVERY_FEE;

            BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalAmount = subtotal.add(deliveryFee).add(tax);

            request.setAttribute("restaurant", restaurant);
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("menuItems", menuItems);
            request.setAttribute("addresses", addresses);
            request.setAttribute("subtotal", subtotal.setScale(2, RoundingMode.HALF_UP));
            request.setAttribute("deliveryFee", deliveryFee);
            request.setAttribute("tax", tax);
            request.setAttribute("totalAmount", totalAmount);

            request.getRequestDispatcher("/Checkout.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load checkout page.", e);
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

        HttpSession session = request.getSession();

        String addressIdParam = request.getParameter("addressId");
        String paymentMethod = request.getParameter("paymentMethod");

        int addressId;
        try {
            addressId = Integer.parseInt(addressIdParam);
            if (addressId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            session.setAttribute("checkoutError", "Please select a valid delivery address.");
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        if (paymentMethod == null ||
            (!paymentMethod.equals("CARD") &&
             !paymentMethod.equals("UPI") &&
             !paymentMethod.equals("COD"))) {

            session.setAttribute("checkoutError", "Please select a valid payment method.");
            response.sendRedirect(request.getContextPath() + "/checkout");
            return;
        }

        try {
            UserAddress selectedAddress = addressDAO.getAddressById(addressId, user.getUserId());
            if (selectedAddress == null) {
                session.setAttribute("checkoutError", "Selected delivery address was not found.");
                response.sendRedirect(request.getContextPath() + "/checkout");
                return;
            }

            Cart cart = cartDAO.getCartByUserId(user.getUserId());
            if (cart == null) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            List<CartItem> cartItems = cartItemDAO.getCartItemsByCartId(cart.getCartId());
            if (cartItems.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            Integer restaurantId = null;
            BigDecimal subtotal = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();

            for (CartItem cartItem : cartItems) {
                MenuItem menuItem = menuItemDAO.getMenuItemById(cartItem.getItemId());

                if (menuItem == null ||
                    !"AVAILABLE".equalsIgnoreCase(menuItem.getAvailabilityStatus())) {

                    session.setAttribute(
                        "cartMessage",
                        "One or more items in your cart became unavailable."
                    );
                    response.sendRedirect(request.getContextPath() + "/cart");
                    return;
                }

                if (restaurantId == null) {
                    restaurantId = menuItem.getRestaurantId();
                } else if (restaurantId != menuItem.getRestaurantId()) {
                    session.setAttribute(
                        "cartMessage",
                        "Cart items must belong to a single restaurant."
                    );
                    response.sendRedirect(request.getContextPath() + "/cart");
                    return;
                }

                BigDecimal unitPrice = menuItem.getPrice();
                BigDecimal lineSubtotal = unitPrice
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

                subtotal = subtotal.add(lineSubtotal);

                OrderItem orderItem = new OrderItem();
                orderItem.setItemId(menuItem.getItemId());
                orderItem.setItemName(menuItem.getItemName());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPrice(unitPrice);
                orderItem.setSubtotal(lineSubtotal);
                orderItems.add(orderItem);
            }

            subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
            BigDecimal deliveryFee = subtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_DELIVERY_FEE;
            BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalAmount = subtotal.add(deliveryFee).add(tax);

            Order order = new Order();
            order.setUserId(user.getUserId());
            order.setRestaurantId(restaurantId);
            order.setAddressId(addressId);
            order.setSubtotal(subtotal);
            order.setDeliveryFee(deliveryFee);
            order.setTax(tax);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("CONFIRMED");

            int orderId = orderDAO.createOrder(order);
            if (orderId <= 0) {
                session.setAttribute("checkoutError", "Unable to place order. Please try again.");
                response.sendRedirect(request.getContextPath() + "/checkout");
                return;
            }

            for (OrderItem orderItem : orderItems) {
                orderItem.setOrderId(orderId);
                orderItemDAO.addOrderItem(orderItem);
            }

            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setPaymentMethod(paymentMethod);
            payment.setAmount(totalAmount);

            if ("COD".equals(paymentMethod)) {
                payment.setTransactionId("COD-" + orderId);
                payment.setPaymentStatus("PENDING");
            } else {
                String txnRef = "TXN-" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .substring(0, 12)
                    .toUpperCase();
                payment.setTransactionId(txnRef);
                payment.setPaymentStatus("PAID");
            }

            paymentDAO.createPayment(payment);
            cartItemDAO.clearCart(cart.getCartId());

            response.sendRedirect(
                request.getContextPath() + "/orders?orderId=" + orderId + "&placed=1"
            );

        } catch (SQLException e) {
            throw new ServletException("Unable to complete checkout.", e);
        }
    }
}
