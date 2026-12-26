package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.Login;
import com.helpdesk.service.UserService;
import com.helpdesk.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-user")
public class UpdateUserServlet extends HttpServlet {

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

        int userId = HtmlUtil.parsePositiveInt(request.getParameter("userId"));
        String role = request.getParameter("role");

        if (userId <= 0) {
            response.sendRedirect(request.getContextPath() + "/users?error=invalidid");
            return;
        }

        if (role == null || role.trim().isEmpty()
                || (!"Admin".equalsIgnoreCase(role.trim())
                    && !"Agent".equalsIgnoreCase(role.trim())
                    && !"User".equalsIgnoreCase(role.trim()))) {
            response.sendRedirect(request.getContextPath() + "/users?error=invalidrole");
            return;
        }

        userService.updateUserRole(userId, role.trim());

        response.sendRedirect(request.getContextPath() + "/users");
    }
}