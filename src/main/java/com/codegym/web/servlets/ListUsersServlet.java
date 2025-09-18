package com.codegym.web.servlets;

import com.codegym.web.repository.InMemoryUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet(name = "listUsersServlet", value = "/users")
public class ListUsersServlet extends BaseUserServlet {
    private static final Logger LOGGER = LoggerFactory.getLogger(ListUsersServlet.class);

    public ListUsersServlet(InMemoryUserRepository userRepository) {
        super(userRepository);
        LOGGER.info("ListUsersServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LOGGER.debug("Handling GET request for /users");
        forwardToUsers(req, resp, null);
    }
}