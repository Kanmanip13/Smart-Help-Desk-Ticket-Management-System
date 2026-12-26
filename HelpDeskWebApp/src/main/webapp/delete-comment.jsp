<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");
    String role = loginUser != null ? loginUser.getRole() : "";
    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    String dashboardLink = HtmlUtil.dashboardPath(role);
    String prefillCommentId = request.getParameter("commentId");
    if (HtmlUtil.parsePositiveInt(prefillCommentId) <= 0) {
        prefillCommentId = "";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Delete Comment</title>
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
    <h1 class="page-title">Delete Comment</h1>
    <p class="page-subtitle">Enter the Comment ID you want to delete.</p>

    <div class="form-card">
        <form action="delete-comment" method="post">
            <label for="commentId">Comment ID</label>
            <input type="number" id="commentId" name="commentId" min="1"
                   value="<%= HtmlUtil.escape(prefillCommentId) %>"
                   placeholder="Enter comment ID" required>

            <button type="submit" class="btn btn-danger"
                    onclick="return confirm('Are you sure you want to delete this comment?');">
                Delete Comment
            </button>
            <a href="tickets" class="btn">Back to Tickets</a>
        </form>
    </div>
</div>

</body>
</html>
