package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.Login;
import com.helpdesk.service.LoginService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private LoginService loginService;

    @Override
    public void init() throws ServletException {
        loginService = new LoginService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        Login login = loginService.authenticate(username, password);

        if (login != null) {
            String role = login.getRole() != null ? login.getRole().trim() : "";

            if (!"Admin".equalsIgnoreCase(role)
                    && !"Agent".equalsIgnoreCase(role)
                    && !"User".equalsIgnoreCase(role)) {
                response.sendRedirect(request.getContextPath() + "/login.jsp?error=role");
                return;
            }

            // Never store passwords in the session
            login.setPassword(null);
            login.setRole(role);

            // Prevent session fixation by creating a fresh session on login
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = request.getSession(true);

            session.setAttribute("loginUser", login);
            session.setAttribute("userId", login.getUserId());
            session.setAttribute("username", login.getUsername());
            session.setAttribute("role", role);

            if ("Admin".equalsIgnoreCase(role)) {
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp");
            } else if ("Agent".equalsIgnoreCase(role)) {
                response.sendRedirect(request.getContextPath() + "/agent-dashboard");
            } else {
                response.sendRedirect(request.getContextPath() + "/user-dashboard");
            }

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?error=invalid");
        }
    }
}