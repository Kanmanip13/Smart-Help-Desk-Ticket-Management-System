<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.helpdesk.model.Comment" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");
    String role = loginUser != null ? loginUser.getRole() : "";
    int currentUserId = loginUser != null ? loginUser.getUserId() : -1;
    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    boolean isAgent = "Agent".equalsIgnoreCase(role);
    String dashboardLink = HtmlUtil.dashboardPath(role);

    Object ticketIdAttr = request.getAttribute("ticketId");
    String ticketIdDisplay = ticketIdAttr != null ? ticketIdAttr.toString() : request.getParameter("ticketId");
    if (HtmlUtil.parsePositiveInt(ticketIdDisplay) <= 0) {
        ticketIdDisplay = "";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Comments</title>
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

    <h1 class="page-title">Ticket Comments</h1>
    <p class="page-subtitle">
        Ticket ID: <strong><%= HtmlUtil.escape(ticketIdDisplay) %></strong>
    </p>

    <div class="content-card">
        <%
            @SuppressWarnings("unchecked")
            List<Comment> comments = (List<Comment>) request.getAttribute("comments");
            @SuppressWarnings("unchecked")
            Map<Integer, String> userNames = (Map<Integer, String>) request.getAttribute("userNames");

            if (comments != null && !comments.isEmpty()) {
        %>

        <table>
            <tr>
                <th>Comment ID</th>
                <th>User</th>
                <th>Comment</th>
                <th>Date</th>
                <th>Action</th>
            </tr>

            <%
                for (Comment comment : comments) {
                    String userName = "Unknown User";
                    if (userNames != null && userNames.containsKey(comment.getUserId())) {
                        userName = userNames.get(comment.getUserId());
                    }
                    boolean canDelete = isAdmin || isAgent || comment.getUserId() == currentUserId;
            %>
            <tr>
                <td><%= comment.getCommentId() %></td>
                <td><%= HtmlUtil.escape(userName) %></td>
                <td><%= HtmlUtil.escape(comment.getCommentText()) %></td>
                <td><%= HtmlUtil.escape(comment.getCommentDate()) %></td>
                <td>
                    <% if (canDelete) { %>
                        <form action="delete-comment" method="post" class="inline-form"
                              onsubmit="return confirm('Delete this comment?');">
                            <input type="hidden" name="commentId" value="<%= comment.getCommentId() %>">
                            <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                        </form>
                    <% } %>
                </td>
            </tr>
            <% } %>
        </table>

        <% } else { %>
            <p>No comments found for this ticket.</p>
        <% } %>
    </div>

    <div class="content-card">
        <a href="add-comment.jsp<%= ticketIdDisplay.isEmpty() ? "" : "?ticketId=" + HtmlUtil.escape(ticketIdDisplay) %>" class="btn">
            Add Comment
        </a>
        <a href="tickets" class="btn">Back to Tickets</a>
    </div>

</div>

</body>
</html>
