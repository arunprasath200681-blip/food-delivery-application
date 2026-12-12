
package com.yomato.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.yomato.dao.RestaurantDAO;
import com.yomato.dao.MenuCategoryDAO;
import com.yomato.dao.MenuItemDAO;

import com.yomato.daoimpl.RestaurantDAOImpl;
import com.yomato.daoimpl.MenuCategoryDAOImpl;
import com.yomato.daoimpl.MenuItemDAOImpl;

import com.yomato.model.Restaurant;
import com.yomato.model.MenuCategory;
import com.yomato.model.MenuItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/menu")
public class MenuServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RestaurantDAO restaurantDAO;
    private MenuCategoryDAO categoryDAO;
    private MenuItemDAO menuItemDAO;

    @Override
    public void init() throws ServletException {

        restaurantDAO = new RestaurantDAOImpl();
        categoryDAO = new MenuCategoryDAOImpl();
        menuItemDAO = new MenuItemDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("restaurantId");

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

            List<MenuCategory> categories =
                    categoryDAO.getCategoriesByRestaurantId(restaurantId);

            List<MenuItem> menuItems =
                    menuItemDAO.getMenuItemsByRestaurantId(restaurantId);

            Map<Integer, List<MenuItem>> categoryItems =
                    new HashMap<>();

            for (MenuCategory category : categories) {
                categoryItems.put(
                    category.getCategoryId(),
                    new ArrayList<MenuItem>()
                );
            }

            for (MenuItem item : menuItems) {

                if ("AVAILABLE".equalsIgnoreCase(
                        item.getAvailabilityStatus())) {

                    List<MenuItem> items =
                            categoryItems.get(item.getCategoryId());

                    if (items != null) {
                        items.add(item);
                    }
                }
            }

            request.setAttribute("restaurant", restaurant);
            request.setAttribute("categories", categories);
            request.setAttribute("categoryItems", categoryItems);

            request.getRequestDispatcher("/Menu.jsp")
                   .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid restaurant ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to load restaurant menu.", e
            );
        }
    }
}
