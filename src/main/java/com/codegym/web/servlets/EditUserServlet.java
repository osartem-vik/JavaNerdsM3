package com.codegym.web.servlets;
import com.codegym.exception.UserNotFoundException;
import com.codegym.utils.UserUtils;
import com.codegym.web.model.User;
import com.codegym.web.repository.InMemoryUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/users/edit")
public class EditUserServlet extends BaseUserServlet {
    public EditUserServlet(InMemoryUserRepository userRepository) {
        super(userRepository);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Long id = UserUtils.parseId(req.getParameter("id"));
            User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
            req.setAttribute("mode", "edit");
            req.setAttribute("user", user);
            req.getRequestDispatcher(FORM_JSP).forward(req, resp);
        } catch (ServletException e) {
            sendError(req, resp, 404, e.getMessage());
        }
    }
}
