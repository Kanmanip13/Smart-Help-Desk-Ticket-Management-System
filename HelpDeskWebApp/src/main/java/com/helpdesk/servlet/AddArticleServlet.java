package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.KBArticle;
import com.helpdesk.model.Login;
import com.helpdesk.service.KBArticleService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-article")
public class AddArticleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private KBArticleService articleService;

    @Override
    public void init() throws ServletException {
        articleService = new KBArticleService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Login loginUser = session != null ? (Login) session.getAttribute("loginUser") : null;

        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        if (!"Admin".equalsIgnoreCase(loginUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied: Admin role required.");
            return;
        }

        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String category = request.getParameter("category");

        if (title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()
                || category == null || category.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/add-article.jsp?error=missing");
            return;
        }

        KBArticle article = new KBArticle();

        article.setTitle(title.trim());
        article.setContent(content.trim());
        article.setCategory(category.trim());

        articleService.createArticle(article);

        response.sendRedirect(
                request.getContextPath() + "/articles");
    }
}