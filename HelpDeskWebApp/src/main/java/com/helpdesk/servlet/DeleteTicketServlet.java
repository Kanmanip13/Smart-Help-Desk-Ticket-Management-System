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

@WebServlet("/delete-ticket")
public class DeleteTicketServlet extends HttpServlet {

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

        // Only Admin can delete tickets
        if (!"Admin".equalsIgnoreCase(loginUser.getRole())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Access denied: Admin role required.");
            return;
        }

        int ticketId = HtmlUtil.parsePositiveInt(request.getParameter("ticketId"));
        if (ticketId <= 0) {
            response.sendRedirect(request.getContextPath() + "/tickets?error=invalidid");
            return;
        }

        ticketService.deleteTicket(ticketId);

        response.sendRedirect(
                request.getContextPath() + "/tickets");
    }
}