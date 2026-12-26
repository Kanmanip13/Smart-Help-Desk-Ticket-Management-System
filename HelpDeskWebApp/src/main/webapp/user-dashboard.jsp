<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.helpdesk.model.Login" %>
<%@ page import="com.helpdesk.model.Ticket" %>
<%@ page import="com.helpdesk.service.TicketService" %>
<%@ page import="com.helpdesk.util.HtmlUtil" %>

<%
    Login loginUser = (Login) session.getAttribute("loginUser");

    if (loginUser == null ||
        !"User".equalsIgnoreCase(loginUser.getRole())) {

        response.sendRedirect("login.jsp");
        return;
    }

    TicketService ticketService = new TicketService();
    List<Ticket> myTickets = ticketService.viewTicketsCreatedByUser(loginUser.getUserId());
    int totalMine = myTickets.size();
    int openMine = 0;
    int progressMine = 0;
    int resolvedMine = 0;
    for (Ticket t : myTickets) {
        if ("Open".equalsIgnoreCase(t.getStatus())) {
            openMine++;
        } else if ("In Progress".equalsIgnoreCase(t.getStatus())) {
            progressMine++;
        } else if ("Resolved".equalsIgnoreCase(t.getStatus()) || "Closed".equalsIgnoreCase(t.getStatus())) {
            resolvedMine++;
        }
    }
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <title>Smart Help Desk - User Dashboard</title>

    <link rel="stylesheet" href="css/style.css">

</head>

<body>

<!-- ================= NAVBAR ================= -->

<div class="navbar">

    <div class="logo">
        Smart Help Desk
    </div>

    <div class="nav-links">

        <a href="user-dashboard">
            Dashboard
        </a>

        <a href="create-ticket.jsp">
            Create Ticket
        </a>

        <a href="tickets">
            My Tickets
        </a>

        <a href="add-comment.jsp">
            Comments
        </a>

        <a href="articles">
            Knowledge Base
        </a>

        <a href="logout">
            Logout
        </a>

    </div>

</div>


<!-- ================= MAIN CONTENT ================= -->

<div class="main-content">

    <h1 class="page-title">
        User Dashboard
    </h1>

    <p class="page-subtitle">
        Welcome back,
        <strong><%= HtmlUtil.escape(loginUser.getUsername()) %></strong> 👋
    </p>


    <!-- ================= DASHBOARD CARDS ================= -->

    <div class="dashboard-cards">

        <div class="dashboard-card">
            <h3>My Tickets</h3>
            <div class="number"><%= totalMine %></div>
        </div>

        <div class="dashboard-card">
            <h3>Open</h3>
            <div class="number"><%= openMine %></div>
        </div>

        <div class="dashboard-card">
            <h3>In Progress</h3>
            <div class="number"><%= progressMine %></div>
        </div>

        <div class="dashboard-card">
            <h3>Resolved / Closed</h3>
            <div class="number"><%= resolvedMine %></div>
        </div>

    </div>


    <!-- ================= TICKET SECTION ================= -->

    <div class="content-card">

        <h2>My Tickets</h2>

        <p class="page-subtitle">
            Create a new support ticket or view your existing tickets.
        </p>

        <a href="create-ticket.jsp" class="btn">
            Create Ticket
        </a>

        <a href="tickets" class="btn">
            View My Tickets
        </a>

    </div>


    <!-- ================= COMMENTS ================= -->

    <div class="content-card">

        <h2>Comments</h2>

        <p class="page-subtitle">
            Add comments to your support tickets.
        </p>

        <a href="add-comment.jsp" class="btn">
            Add Comment
        </a>

    </div>


    <!-- ================= KNOWLEDGE BASE ================= -->

    <div class="content-card">

        <h2>Knowledge Base</h2>

        <p class="page-subtitle">
            Find helpful articles and solutions for common problems.
        </p>

        <a href="articles" class="btn">
            View Knowledge Base
        </a>

    </div>

</div>

</body>
</html>