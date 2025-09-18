package com.codegym.web.servlets;

import com.codegym.utils.UserUtils;
import com.codegym.web.model.User;
import com.codegym.web.repository.InMemoryUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/users/update")
public class UpdateUserServlet extends BaseUserServlet {
    public UpdateUserServlet(InMemoryUserRepository userRepository) {
        super(userRepository);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = UserUtils.bindUser(req);
            if (!userRepository.update(user)) {
                throw new ServletException("Failed to update user");
            }
            LOGGER.info("User updated: " + user);
            forwardToUsers(req, resp, "User updated successfully");
        } catch (ServletException e) {
            sendError(req, resp, 400, e.getMessage());
        }
    }
}