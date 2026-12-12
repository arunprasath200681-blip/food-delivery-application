
package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.yomato.dao.RestaurantDAO;
import com.yomato.daoimpl.RestaurantDAOImpl;
import com.yomato.model.Restaurant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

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

        try {
            List<Restaurant> restaurants =
                    restaurantDAO.getAllActiveRestaurants();

            request.setAttribute("restaurants", restaurants);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load restaurants from database.", e);
        }

        request.getRequestDispatcher("/Home.jsp")
               .forward(request, response);
    }
}
