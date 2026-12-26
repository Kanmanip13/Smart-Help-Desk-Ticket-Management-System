<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    String prefillArticleId = request.getParameter("articleId");
    if (HtmlUtil.parsePositiveInt(prefillArticleId) <= 0) {
        prefillArticleId = "";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Delete Article</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<div class="navbar">
    <div class="logo">Smart Help Desk</div>
    <div class="nav-links">
        <a href="admin-dashboard.jsp">Dashboard</a>
        <a href="tickets">Tickets</a>
        <a href="users">Users</a>
        <a href="articles">Knowledge Base</a>
        <a href="logout">Logout</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Delete Knowledge Base Article</h1>
    <p class="page-subtitle">Enter the Article ID you want to delete.</p>

    <div class="form-card">
        <form action="delete-article" method="post">
            <label for="articleId">Article ID</label>
            <input type="number" id="articleId" name="articleId" min="1"
                   value="<%= HtmlUtil.escape(prefillArticleId) %>"
                   placeholder="Enter article ID" required>

            <button type="submit" class="btn btn-danger"
                    onclick="return confirm('Are you sure you want to delete this article?');">
                Delete Article
            </button>
            <a href="articles" class="btn">Back to Knowledge Base</a>
        </form>
    </div>
</div>

</body>
</html>
