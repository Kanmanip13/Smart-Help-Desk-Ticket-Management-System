<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");
    String role = loginUser != null ? loginUser.getRole() : "";
    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    String dashboardLink = HtmlUtil.dashboardPath(role);
    String prefillTicketId = request.getParameter("ticketId");
    if (HtmlUtil.parsePositiveInt(prefillTicketId) <= 0) {
        prefillTicketId = "";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Update Ticket</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<div class="navbar">
    <div class="logo">Smart Help Desk</div>
    <div class="nav-links">
        <a href="<%= dashboardLink %>">Dashboard</a>
        <a href="tickets">Tickets</a>
        <% if (isAdmin) { %>
            <a href="users">Users</a>
        <% } %>
        <a href="articles">Knowledge Base</a>
        <a href="logout">Logout</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Update Ticket Status</h1>
    <p class="page-subtitle">Update the status of a support ticket.</p>

    <div class="form-card">
        <form action="update-ticket" method="post">

            <label for="ticketId">Ticket ID</label>
            <input type="number" id="ticketId" name="ticketId" min="1"
                   value="<%= HtmlUtil.escape(prefillTicketId) %>"
                   placeholder="Enter ticket ID" required>

            <label for="status">New Status</label>
            <select id="status" name="status" required>
                <option value="">Select Status</option>
                <option value="Open">Open</option>
                <option value="In Progress">In Progress</option>
                <option value="Resolved">Resolved</option>
                <option value="Closed">Closed</option>
            </select>

            <button type="submit" class="btn">Update Status</button>
            <a href="tickets" class="btn">Cancel</a>
        </form>
    </div>
</div>

</body>
</html>
