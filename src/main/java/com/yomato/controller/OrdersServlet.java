package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yomato.dao.OrderDAO;
import com.yomato.dao.OrderItemDAO;
import com.yomato.dao.PaymentDAO;
import com.yomato.dao.RestaurantDAO;
import com.yomato.dao.UserAddressDAO;
import com.yomato.daoimpl.OrderDAOImpl;
import com.yomato.daoimpl.OrderItemDAOImpl;
import com.yomato.daoimpl.PaymentDAOImpl;
import com.yomato.daoimpl.RestaurantDAOImpl;
import com.yomato.daoimpl.UserAddressDAOImpl;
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

@WebServlet("/orders")
public class OrdersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private PaymentDAO paymentDAO;
    private RestaurantDAO restaurantDAO;
    private UserAddressDAO addressDAO;

    @Override
    public void init() throws ServletException {
        orderDAO = new OrderDAOImpl();
        orderItemDAO = new OrderItemDAOImpl();
        paymentDAO = new PaymentDAOImpl();
        restaurantDAO = new RestaurantDAOImpl();
        addressDAO = new UserAddressDAOImpl();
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

        String orderIdParam = request.getParameter("orderId");

        try {
            if (orderIdParam != null && !orderIdParam.trim().isEmpty()) {
                int orderId;
                try {
                    orderId = Integer.parseInt(orderIdParam.trim());
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID.");
                    return;
                }

                Order order = orderDAO.getOrderById(orderId);
                if (order == null || order.getUserId() != user.getUserId()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found.");
                    return;
                }

                List<OrderItem> orderItems = orderItemDAO.getOrderItemsByOrderId(orderId);
                Payment payment = paymentDAO.getPaymentByOrderId(orderId);
                Restaurant restaurant = restaurantDAO.getRestaurantById(order.getRestaurantId());
                UserAddress address = addressDAO.getAddressById(order.getAddressId(), user.getUserId());

                request.setAttribute("order", order);
                request.setAttribute("orderItems", orderItems);
                request.setAttribute("payment", payment);
                request.setAttribute("restaurant", restaurant);
                request.setAttribute("address", address);

                request.getRequestDispatcher("/OrderDetails.jsp").forward(request, response);
                return;
            }

            List<Order> orders = orderDAO.getOrdersByUserId(user.getUserId());
            Map<Integer, Restaurant> restaurants = new HashMap<>();
            Map<Integer, Payment> payments = new HashMap<>();

            for (Order order : orders) {
                if (!restaurants.containsKey(order.getRestaurantId())) {
                    Restaurant r = restaurantDAO.getRestaurantById(order.getRestaurantId());
                    if (r != null) {
                        restaurants.put(order.getRestaurantId(), r);
                    }
                }
                Payment p = paymentDAO.getPaymentByOrderId(order.getOrderId());
                if (p != null) {
                    payments.put(order.getOrderId(), p);
                }
            }

            request.setAttribute("orders", orders);
            request.setAttribute("restaurants", restaurants);
            request.setAttribute("payments", payments);

            request.getRequestDispatcher("/Orders.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load orders.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request, response);
        if (user == null) {
            return;
        }

        String action = request.getParameter("action");
        if (!"cancel".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order action.");
            return;
        }

        int orderId;
        try {
            orderId = Integer.parseInt(request.getParameter("orderId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID.");
            return;
        }

        try {
            Order order = orderDAO.getOrderById(orderId);
            if (order == null || order.getUserId() != user.getUserId()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found.");
                return;
            }

            String status = order.getOrderStatus();
            if ("PLACED".equalsIgnoreCase(status) || "CONFIRMED".equalsIgnoreCase(status)) {
                orderDAO.updateOrderStatus(orderId, "CANCELLED");
                request.getSession().setAttribute(
                    "orderMessage",
                    "Order #" + orderId + " has been cancelled."
                );
            } else {
                request.getSession().setAttribute(
                    "orderMessage",
                    "Order #" + orderId + " cannot be cancelled at this stage."
                );
            }

            response.sendRedirect(request.getContextPath() + "/orders?orderId=" + orderId);

        } catch (SQLException e) {
            throw new ServletException("Unable to update order.", e);
        }
    }
}
