package com.book.servlet;

import com.book.service.UserService;
import com.book.service.impl.UserServiceImpl;
import com.book.utils.ThymeleafUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.context.Context;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    UserService service;
    @Override
    public void init() throws ServletException {
        service = new UserServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //ServletContext对象  全局唯一  可以通过getServletContext()来获取到此对象 此对象也能设置附加值
        Context context = new Context();

        //doPost这里如果传入 “登录失败”的话
        if(req.getSession().getAttribute("login-failure") != null){
            context.setVariable("failure", true);
            req.getSession().removeAttribute("login-failure");
        }
        // 渲染 "login.html" 模板，并将结果写入 HTTP 响应流
        ThymeleafUtil.process("login.html",context,resp.getWriter());
        //context.removeVariable("failure");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String remember = req.getParameter("remember-me");
        //调用用户session验证的方法 auth
        if(service.auth(username,password,req.getSession()) == true){
            //登录跳转成功
            //resp.sendRedirect("index");
            resp.getWriter().write("Login success");
        }else{

            //需要在 login界面显示 登录失败的红字
            req.getSession().setAttribute("login-failure",new Object());
            //如果登录失败 丢给doGet方法处理
            this.doGet(req, resp);
        }
    }
}
