package com.helpdesk.servlet;

import java.io.IOException;
import java.util.Set;

import com.helpdesk.model.Login;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class RoleFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "",
            "/",
            "/login",
            "/login.jsp",
            "/logout"
    );

    private static final Set<String> ADMIN_ONLY_PATHS = Set.of(
            "/admin-dashboard.jsp",
            "/users",
            "/users.jsp",
            "/create-user",
            "/create-user.jsp",
            "/update-user",
            "/update-user.jsp",
            "/delete-user",
            "/delete-user.jsp",
            "/assign-ticket",
            "/assign-ticket.jsp",
            "/delete-ticket",
            "/delete-ticket.jsp",
            "/add-article",
            "/add-article.jsp",
            "/update-article",
            "/update-article.jsp",
            "/delete-article",
            "/delete-article.jsp"
    );

    private static final Set<String> AGENT_ONLY_PATHS = Set.of(
            "/agent-dashboard",
            "/agent-dashboard.jsp"
    );

    private static final Set<String> USER_ONLY_PATHS = Set.of(
            "/user-dashboard",
            "/user-dashboard.jsp"
    );

    private static final Set<String> ADMIN_OR_USER_PATHS = Set.of(
            "/create-ticket",
            "/create-ticket.jsp"
    );

    private static final Set<String> ADMIN_OR_AGENT_PATHS = Set.of(
            "/update-ticket",
            "/update-ticket.jsp"
    );

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String servletPath = req.getServletPath() != null ? req.getServletPath() : "";
        String pathInfo = req.getPathInfo() != null ? req.getPathInfo() : "";
        String path = servletPath + pathInfo;

        // Normalize repeated leading slashes
        while (path.startsWith("//")) {
            path = path.substring(1);
        }

        // Allow public pages and static CSS assets
        if (PUBLIC_PATHS.contains(path) || path.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Login loginUser = session != null ? (Login) session.getAttribute("loginUser") : null;
        String role = loginUser != null && loginUser.getRole() != null
                ? loginUser.getRole().trim()
                : null;

        if (loginUser == null || role == null || role.isEmpty()) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        boolean isAdmin = "Admin".equalsIgnoreCase(role);
        boolean isAgent = "Agent".equalsIgnoreCase(role);
        boolean isUser = "User".equalsIgnoreCase(role);

        if (!isAdmin && !isAgent && !isUser) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?error=role");
            return;
        }

        // Prevent browser from caching protected pages after logout
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        // Case-insensitive match against path sets
        String lowerPath = path.toLowerCase();

        if (ADMIN_ONLY_PATHS.contains(lowerPath) && !isAdmin) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Admin role required.");
            return;
        }

        if (AGENT_ONLY_PATHS.contains(lowerPath) && !isAgent) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Agent role required.");
            return;
        }

        if (USER_ONLY_PATHS.contains(lowerPath) && !isUser) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: User role required.");
            return;
        }

        if (ADMIN_OR_USER_PATHS.contains(lowerPath) && !(isAdmin || isUser)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Admin or User role required.");
            return;
        }

        if (ADMIN_OR_AGENT_PATHS.contains(lowerPath) && !(isAdmin || isAgent)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Admin or Agent role required.");
            return;
        }

        chain.doFilter(request, response);
    }
}