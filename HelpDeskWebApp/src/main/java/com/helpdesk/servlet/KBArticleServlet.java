package com.helpdesk.servlet;

import java.io.IOException;
import java.util.List;

import com.helpdesk.model.KBArticle;
import com.helpdesk.model.Login;
import com.helpdesk.service.KBArticleService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/articles")
public class KBArticleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private KBArticleService articleService;

    @Override
    public void init() throws ServletException {
        articleService = new KBArticleService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Login loginUser = session != null ? (Login) session.getAttribute("loginUser") : null;

        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String keyword = request.getParameter("keyword");
        if (keyword != null) {
            keyword = keyword.trim();
        }

        List<KBArticle> articles;

        if (keyword == null || keyword.isEmpty()) {
            articles = articleService.viewArticles();
        } else {
            articles = articleService.searchArticles(keyword);
        }

        request.setAttribute("articles", articles);
        request.setAttribute("keyword", keyword != null ? keyword : "");

        request.getRequestDispatcher("/articles.jsp")
               .forward(request, response);
    }
}