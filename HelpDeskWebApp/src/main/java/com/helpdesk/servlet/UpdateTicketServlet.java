package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.Login;
import com.helpdesk.service.TicketService;
import com.helpdesk.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-ticket")
public class UpdateTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TicketService ticketService;

    @Override
    public void init() throws ServletException {
        ticketService = new TicketService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check login
        if (session == null ||
            session.getAttribute("loginUser") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        Login loginUser =
                (Login) session.getAttribute("loginUser");

        int ticketId = HtmlUtil.parsePositiveInt(request.getParameter("ticketId"));
        String status = request.getParameter("status");

        if (ticketId <= 0 || status == null || status.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/tickets?error=invalidid");
            return;
        }
        status = status.trim();

        // Admin can update any ticket
        if ("Admin".equalsIgnoreCase(loginUser.getRole())) {

            ticketService.updateTicketStatus(ticketId, status);

        }

        // Agent can update only assigned tickets
        else if ("Agent".equalsIgnoreCase(loginUser.getRole())) {

            boolean assigned =
                    ticketService.isTicketAssignedToUser(
                            ticketId,
                            loginUser.getUserId());

            if (assigned) {

                ticketService.updateTicketStatus(
                        ticketId,
                        status);

            } else {

                response.sendRedirect(
                        request.getContextPath()
                        + "/tickets?error=notassigned");
                return;
            }
        }

        // User cannot update ticket status
        else {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Access denied: Admin or Agent role required.");
            return;
        }

        response.sendRedirect(
                request.getContextPath() + "/tickets");
    }
}