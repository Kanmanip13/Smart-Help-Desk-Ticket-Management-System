<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Smart Help Desk - Add Article</title>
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
    <h1 class="page-title">Add Knowledge Base Article</h1>
    <p class="page-subtitle">Create a new support article.</p>

    <% if ("missing".equals(request.getParameter("error"))) { %>
        <div class="content-card"><p class="error">Please fill in all article fields.</p></div>
    <% } %>

    <div class="form-card">
        <form action="add-article" method="post">
            <label for="title">Title</label>
            <input type="text" id="title" name="title" placeholder="Enter article title" required>

            <label for="content">Content</label>
            <textarea id="content" name="content" placeholder="Enter article content" required></textarea>

            <label for="category">Category</label>
            <input type="text" id="category" name="category" placeholder="Enter category" required>

            <button type="submit" class="btn">Add Article</button>
            <a href="articles" class="btn">Back to Knowledge Base</a>
        </form>
    </div>
</div>

</body>
</html>
