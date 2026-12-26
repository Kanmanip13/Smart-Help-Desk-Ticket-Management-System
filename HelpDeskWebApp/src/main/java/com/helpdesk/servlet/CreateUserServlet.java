package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.Login;
import com.helpdesk.model.User;
import com.helpdesk.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/create-user")
public class CreateUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Login loginUser = session != null ? (Login) session.getAttribute("loginUser") : null;

        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        if (!"Admin".equalsIgnoreCase(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Admin role required.");
            return;
        }

    	System.out.println("CreateUserServlet is called");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String role = request.getParameter("role");

        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || role == null || role.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/create-user.jsp?error=missing");
            return;
        }

        role = role.trim();
        if (!"Admin".equalsIgnoreCase(role)
                && !"Agent".equalsIgnoreCase(role)
                && !"User".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/create-user.jsp?error=invalidrole");
            return;
        }

        User user = new User();

        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setRole(role);

        userService.createUser(user);

        response.sendRedirect(request.getContextPath() + "/users");
    }
}