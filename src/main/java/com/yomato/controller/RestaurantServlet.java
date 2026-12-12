
package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.yomato.dao.RestaurantDAO;
import com.yomato.daoimpl.RestaurantDAOImpl;
import com.yomato.model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/restaurant")
public class RestaurantServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantDAO restaurantDAO;

    @Override
    public void init() throws ServletException {
        restaurantDAO = new RestaurantDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");

        if (id == null || id.trim().isEmpty()) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Restaurant ID is required."
            );
            return;
        }

        try {
            int restaurantId = Integer.parseInt(id);

            Restaurant restaurant =
                    restaurantDAO.getRestaurantById(restaurantId);

            if (restaurant == null ||
                !"ACTIVE".equalsIgnoreCase(restaurant.getStatus())) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Restaurant not found."
                );
                return;
            }

            request.setAttribute("restaurant", restaurant);

            request.getRequestDispatcher("/Restaurant.jsp")
                   .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid restaurant ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to load restaurant details.", e
            );
        }
    }
}
