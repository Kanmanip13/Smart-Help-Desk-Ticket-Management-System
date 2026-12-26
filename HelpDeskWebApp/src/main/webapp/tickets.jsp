<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.model.Ticket" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");
    String role = loginUser != null ? loginUser.getRole() : "";
    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    boolean isAgent = "Agent".equalsIgnoreCase(role);
    String dashboardLink = HtmlUtil.dashboardPath(role);
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Tickets</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<div class="navbar">
    <div class="logo">Smart Help Desk</div>
    <div class="nav-links">
        <a href="<%= dashboardLink %>">Dashboard</a>
        <a href="tickets">Tickets</a>
        <% if (!isAgent) { %>
            <a href="create-ticket.jsp">Create Ticket</a>
        <% } %>
        <% if (isAdmin) { %>
            <a href="users">Users</a>
        <% } %>
        <a href="articles">Knowledge Base</a>
        <a href="logout">Logout</a>
    </div>
</div>

<div class="main-content">

    <h1 class="page-title">Ticket Management</h1>
    <p class="page-subtitle">View and manage your support tickets.</p>

    <%
        String error = request.getParameter("error");
        if ("notassigned".equals(error)) {
    %>
        <div class="content-card"><p class="error">You can update only tickets assigned to you.</p></div>
    <% } else if ("notallowed".equals(error)) { %>
        <div class="content-card"><p class="error">You are not allowed to perform this action.</p></div>
    <% } else if ("commentnotfound".equals(error)) { %>
        <div class="content-card"><p class="error">Comment not found.</p></div>
    <% } else if ("invalidid".equals(error)) { %>
        <div class="content-card"><p class="error">Invalid ticket or comment ID.</p></div>
    <% } %>

    <div class="content-card">
        <h2>Tickets</h2>

        <%
            @SuppressWarnings("unchecked")
            List<Ticket> tickets = (List<Ticket>) request.getAttribute("tickets");
            @SuppressWarnings("unchecked")
            Map<Integer, String> userNames = (Map<Integer, String>) request.getAttribute("userNames");

            if (tickets != null && !tickets.isEmpty()) {
        %>

        <table>
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Description</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Created By</th>
                <th>Assigned To</th>
                <th>Action</th>
            </tr>

            <%
                for (Ticket ticket : tickets) {
                    String creatorName = "Not Available";
                    String assignedName = "Not Assigned";

                    if (ticket.getCreatedBy() > 0 && userNames != null && userNames.containsKey(ticket.getCreatedBy())) {
                        creatorName = userNames.get(ticket.getCreatedBy());
                    }
                    if (ticket.getAssignedTo() > 0 && userNames != null && userNames.containsKey(ticket.getAssignedTo())) {
                        assignedName = userNames.get(ticket.getAssignedTo());
                    }

                    String statusClass = "status-open";
                    if ("In Progress".equalsIgnoreCase(ticket.getStatus())) {
                        statusClass = "status-progress";
                    } else if ("Resolved".equalsIgnoreCase(ticket.getStatus())) {
                        statusClass = "status-resolved";
                    } else if ("Closed".equalsIgnoreCase(ticket.getStatus())) {
                        statusClass = "status-closed";
                    }
            %>
            <tr>
                <td><%= ticket.getTicketId() %></td>
                <td><strong><%= HtmlUtil.escape(ticket.getTitle()) %></strong></td>
                <td><%= HtmlUtil.escape(ticket.getDescription()) %></td>
                <td><%= HtmlUtil.escape(ticket.getPriority()) %></td>
                <td><span class="status <%= statusClass %>"><%= HtmlUtil.escape(ticket.getStatus()) %></span></td>
                <td><%= HtmlUtil.escape(creatorName) %></td>
                <td><%= HtmlUtil.escape(assignedName) %></td>
                <td>
                    <a href="comments?ticketId=<%= ticket.getTicketId() %>" class="btn btn-sm">Comments</a>
                    <% if (isAdmin || isAgent) { %>
                        <a href="update-ticket.jsp?ticketId=<%= ticket.getTicketId() %>" class="btn btn-sm">Update</a>
                    <% } %>
                    <% if (isAdmin) { %>
                        <a href="assign-ticket?ticketId=<%= ticket.getTicketId() %>" class="btn btn-sm btn-success">Assign</a>
                        <a href="delete-ticket.jsp?ticketId=<%= ticket.getTicketId() %>" class="btn btn-sm btn-danger">Delete</a>
                    <% } %>
                </td>
            </tr>
            <% } %>
        </table>

        <% } else { %>
            <p>No tickets found.</p>
        <% } %>
    </div>

    <div class="content-card">
        <h2>Quick Actions</h2>
        <br>
        <% if (!isAgent) { %>
            <a href="create-ticket.jsp" class="btn">Create New Ticket</a>
        <% } %>
        <a href="add-comment.jsp" class="btn">Add Comment</a>
        <a href="<%= dashboardLink %>" class="btn">Back to Dashboard</a>
    </div>

</div>

</body>
</html>
