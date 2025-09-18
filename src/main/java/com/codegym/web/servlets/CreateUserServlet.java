package com.codegym.web.servlets;

import com.codegym.utils.UserUtils;
import com.codegym.web.model.User;
import com.codegym.web.repository.InMemoryUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet(name = "createUserServlet", value = "/users/create")
public class CreateUserServlet extends BaseUserServlet {
    private static final Logger LOGGER = LoggerFactory.getLogger(CreateUserServlet.class);

    public CreateUserServlet(InMemoryUserRepository userRepository) {
        super(userRepository);
        LOGGER.info("CreateUserServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LOGGER.debug("Handling POST request for /users/create");
        try {
            User user = UserUtils.bindUser(req);
            userRepository.save(user);
            LOGGER.info("User created: {}", user.getEmail());
            forwardToUsers(req, resp, "User created successfully");
        } catch (IllegalArgumentException e) {
            LOGGER.error("Failed to create user: {}", e.getMessage());
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}

