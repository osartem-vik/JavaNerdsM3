package com.codegym.utils;

import com.codegym.web.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.logging.Logger;

public class UserUtils {
    private static final Logger LOGGER = Logger.getLogger(UserUtils.class.getName());

    public static User bindUser(HttpServletRequest req) throws ServletException {
        try {
            String idStr = req.getParameter("id");
            String firstName = req.getParameter("firstName");
            String lastName = req.getParameter("lastName");
            String email = req.getParameter("email");
            String ageStr = req.getParameter("age");

            if (firstName == null || firstName.isEmpty()) {
                throw new ServletException("First name is required");
            }
            if (lastName == null || lastName.isEmpty()) {
                throw new ServletException("Last name is required");
            }
            if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new ServletException("Invalid email format");
            }
            if (ageStr == null || ageStr.isEmpty()) {
                throw new ServletException("Age is required");
            }

            int age = Integer.parseInt(ageStr);
            if (age <= 0) {
                throw new ServletException("Age must be positive");
            }

            LOGGER.info("Binding user: " + firstName + " " + lastName);
            if (idStr == null || idStr.isEmpty()) {
                return new User(firstName, lastName, email, age);
            } else {
                Long id = parseId(idStr);
                return new User(id, firstName, lastName, email, age);
            }
        } catch (NumberFormatException e) {
            LOGGER.severe("Invalid number format: " + e.getMessage());
            throw new ServletException("Invalid number format", e);
        }
    }

    public static Long parseId(String idStr) throws ServletException {
        try {
            if (idStr == null || idStr.isEmpty()) {
                throw new ServletException("ID parameter is missing");
            }
            return Long.valueOf(idStr);
        } catch (NumberFormatException e) {
            LOGGER.severe("Invalid ID format: " + e.getMessage());
            throw new ServletException("Invalid ID format", e);
        }
    }
}