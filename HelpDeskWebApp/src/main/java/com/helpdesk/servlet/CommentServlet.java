package com.helpdesk.servlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.helpdesk.model.Comment;
import com.helpdesk.model.Login;
import com.helpdesk.model.Ticket;
import com.helpdesk.model.User;
import com.helpdesk.service.CommentService;
import com.helpdesk.service.TicketService;
import com.helpdesk.service.UserService;
import com.helpdesk.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/comments")
public class CommentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CommentService commentService;
    private TicketService ticketService;
    private UserService userService;

    @Override
    public void init() throws ServletException {
        commentService = new CommentService();
        ticketService = new TicketService();
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Login loginUser = session != null ? (Login) session.getAttribute("loginUser") : null;

        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int ticketId = HtmlUtil.parsePositiveInt(request.getParameter("ticketId"));
        if (ticketId <= 0) {
            response.sendRedirect(request.getContextPath() + "/tickets?error=invalidid");
            return;
        }

        String role = loginUser.getRole();
        int userId = loginUser.getUserId();
        boolean allowed = false;

        if ("Admin".equalsIgnoreCase(role)) {
            allowed = true;
        } else if ("Agent".equalsIgnoreCase(role)) {
            allowed = ticketService.isTicketAssignedToUser(ticketId, userId);
        } else if ("User".equalsIgnoreCase(role)) {
            List<Ticket> tickets = ticketService.viewTicketsCreatedByUser(userId);
            for (Ticket ticket : tickets) {
                if (ticket.getTicketId() == ticketId) {
                    allowed = true;
                    break;
                }
            }
        }

        if (!allowed) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Access denied: you are not permitted to view comments for this ticket.");
            return;
        }

        List<Comment> comments = commentService.viewCommentsByTicket(ticketId);

        Map<Integer, String> userNames = new HashMap<>();
        for (Comment comment : comments) {
            int commentUserId = comment.getUserId();
            if (commentUserId > 0 && !userNames.containsKey(commentUserId)) {
                User user = userService.getUserById(commentUserId);
                if (user != null) {
                    userNames.put(commentUserId, user.getName());
                }
            }
        }

        request.setAttribute("comments", comments);
        request.setAttribute("userNames", userNames);
        request.setAttribute("ticketId", ticketId);

        request.getRequestDispatcher("/comments.jsp")
               .forward(request, response);
    }
}