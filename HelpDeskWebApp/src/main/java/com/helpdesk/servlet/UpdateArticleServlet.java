package com.helpdesk.servlet;

import java.io.IOException;

import com.helpdesk.model.KBArticle;
import com.helpdesk.model.Login;
import com.helpdesk.service.KBArticleService;
import com.helpdesk.util.HtmlUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-article")
public class UpdateArticleServlet extends HttpServlet {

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

        int articleId = HtmlUtil.parsePositiveInt(request.getParameter("articleId"));
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String category = request.getParameter("category");

        if (articleId <= 0) {
            response.sendRedirect(request.getContextPath() + "/articles?error=invalidid");
            return;
        }

        if (title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()
                || category == null || category.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/update-article.jsp?articleId=" + articleId + "&error=missing");
            return;
        }

        KBArticle article = new KBArticle();

        article.setArticleId(articleId);
        article.setTitle(title.trim());
        article.setContent(content.trim());
        article.setCategory(category.trim());

        articleService.updateArticle(article);

        response.sendRedirect(
                request.getContextPath() + "/articles");
    }
}