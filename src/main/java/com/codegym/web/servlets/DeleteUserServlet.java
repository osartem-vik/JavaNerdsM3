package com.codegym.web.servlets;

import com.codegym.exception.UserNotFoundException;
import com.codegym.utils.UserUtils;
import com.codegym.web.repository.InMemoryUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/users/delete")
public class DeleteUserServlet extends BaseUserServlet {
    public DeleteUserServlet(InMemoryUserRepository userRepository) {
        super(userRepository);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long id = UserUtils.parseId(req.getParameter("id"));
            if (userRepository.findById(id).isEmpty()) {
                throw new UserNotFoundException("User not found with id: " + id);
            }
            userRepository.delete(id);
            LOGGER.info("User deleted with id: " + id);
            forwardToUsers(req, resp, "User deleted successfully");
        } catch (ServletException e) {
            sendError(req, resp, 400, e.getMessage());
        }
    }
}
