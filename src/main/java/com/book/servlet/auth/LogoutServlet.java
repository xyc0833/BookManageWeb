package com.book.servlet.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@WebServlet("/logout")//也在过滤器的范围之内 因为过滤器是"/*"对所有生效的
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //退出的话 先删除用户的信息 在去login重定向
        req.getSession().removeAttribute("user");
        resp.sendRedirect("/book_manager/login");
    }
}
