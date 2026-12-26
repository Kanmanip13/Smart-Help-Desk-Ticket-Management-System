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
    <title>Smart Help Desk - Add Comment</title>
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

    <h1 class="page-title">Add Comment</h1>
    <p class="page-subtitle">Add a comment to a support ticket.</p>

    <%
        String error = request.getParameter("error");
        if ("invalidid".equals(error)) {
    %>
        <div class="content-card"><p class="error">Please enter a valid Ticket ID.</p></div>
    <% } else if ("empty".equals(error)) { %>
        <div class="content-card"><p class="error">Comment text cannot be empty.</p></div>
    <% } %>

    <div class="form-card">
        <form action="add-comment" method="post">

            <label for="ticketId">Ticket ID</label>
            <input type="number" id="ticketId" name="ticketId" min="1"
                   value="<%= HtmlUtil.escape(prefillTicketId) %>"
                   placeholder="Enter ticket ID" required>

            <label for="commentText">Comment</label>
            <textarea id="commentText" name="commentText"
                      placeholder="Enter your comment" required></textarea>

            <button type="submit" class="btn">Add Comment</button>
            <a href="<%= prefillTicketId.isEmpty() ? "tickets" : "comments?ticketId=" + HtmlUtil.escape(prefillTicketId) %>" class="btn">
                Cancel
            </a>
        </form>
    </div>

    <div class="content-card">
        <h2>Comment Guidelines</h2>
        <p class="page-subtitle">Use comments to communicate about the ticket.</p>
        <p><strong>Admin:</strong> Can add comments to any ticket.</p>
        <br>
        <p><strong>Agent:</strong> Can comment on tickets assigned to them.</p>
        <br>
        <p><strong>User:</strong> Can comment on tickets created by them.</p>
    </div>

</div>

</body>
</html>
