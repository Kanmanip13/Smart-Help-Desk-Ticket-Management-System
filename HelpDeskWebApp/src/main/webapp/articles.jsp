<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.helpdesk.model.KBArticle" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");
    String role = loginUser != null ? loginUser.getRole() : "";
    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    String dashboardLink = HtmlUtil.dashboardPath(role);
    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) {
        keyword = request.getParameter("keyword");
    }
    if (keyword == null) {
        keyword = "";
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Knowledge Base</title>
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

    <h1 class="page-title">Knowledge Base</h1>
    <p class="page-subtitle">Search and browse helpful support articles.</p>

    <% if ("invalidid".equals(request.getParameter("error"))) { %>
        <div class="content-card"><p class="error">Invalid article ID.</p></div>
    <% } %>

    <div class="content-card">
        <form action="articles" method="get" class="search-bar">
            <input type="text" name="keyword"
                   value="<%= HtmlUtil.escape(keyword) %>"
                   placeholder="Search by title, content, or category...">
            <button type="submit" class="btn">Search</button>
            <% if (!keyword.trim().isEmpty()) { %>
                <a href="articles" class="btn">Clear</a>
            <% } %>
        </form>

        <% if (isAdmin) { %>
            <div style="margin-bottom: 15px;">
                <a href="add-article.jsp" class="btn btn-success">Add Article</a>
            </div>
        <% } %>

        <%
            @SuppressWarnings("unchecked")
            List<KBArticle> articles = (List<KBArticle>) request.getAttribute("articles");
            if (articles != null && !articles.isEmpty()) {
        %>

        <table>
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Content</th>
                <th>Category</th>
                <th>Created Date</th>
                <% if (isAdmin) { %>
                    <th>Actions</th>
                <% } %>
            </tr>

            <% for (KBArticle article : articles) { %>
            <tr>
                <td><%= article.getArticleId() %></td>
                <td><strong><%= HtmlUtil.escape(article.getTitle()) %></strong></td>
                <td><%= HtmlUtil.escape(article.getContent()) %></td>
                <td><%= HtmlUtil.escape(article.getCategory()) %></td>
                <td><%= HtmlUtil.escape(article.getCreatedDate()) %></td>
                <% if (isAdmin) { %>
                    <td>
                        <a href="update-article.jsp?articleId=<%= article.getArticleId() %>" class="btn btn-sm">Edit</a>
                        <a href="delete-article.jsp?articleId=<%= article.getArticleId() %>" class="btn btn-sm btn-danger">Delete</a>
                    </td>
                <% } %>
            </tr>
            <% } %>
        </table>

        <% } else { %>
            <p>No knowledge base articles found.</p>
        <% } %>
    </div>

    <div class="content-card">
        <a href="<%= dashboardLink %>" class="btn">Back to Dashboard</a>
    </div>

</div>

</body>
</html>
