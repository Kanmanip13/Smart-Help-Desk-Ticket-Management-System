package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.Login;
import com.helpdesk.model.Ticket;
import com.helpdesk.service.TicketService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/create-ticket")
public class CreateTicketServlet extends HttpServlet {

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

        if (session == null ||
            session.getAttribute("loginUser") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        Login loginUser =
                (Login) session.getAttribute("loginUser");

        if (!"Admin".equalsIgnoreCase(loginUser.getRole())
                && !"User".equalsIgnoreCase(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Access denied: Admin or User role required.");
            return;
        }

        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String priority = request.getParameter("priority");
        String status = request.getParameter("status");

        if (title == null || title.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || priority == null || priority.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/create-ticket.jsp?error=missing");
            return;
        }

        // Users always create tickets with initial status "Open"
        if ("User".equalsIgnoreCase(loginUser.getRole())
                || status == null || status.trim().isEmpty()) {
            status = "Open";
        }

        Ticket ticket = new Ticket();

        ticket.setTitle(title.trim());
        ticket.setDescription(description.trim());
        ticket.setPriority(priority.trim());
        ticket.setStatus(status.trim());

        // Store the logged-in user's ID as the ticket creator
        ticket.setCreatedBy(loginUser.getUserId());

        ticketService.createTicket(ticket);

        response.sendRedirect(
                request.getContextPath() + "/tickets");
    }
}