package com.book.servlet.auth;

import com.book.service.UserService;
import com.book.service.impl.UserServiceImpl;
import com.book.utils.ThymeleafUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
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

        // 检查是否存在用户名和密码Cookie
        Cookie[] cookies = req.getCookies();
        String username = null;
        String password = null;
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("username")) {
                    username = cookie.getValue();
                } else if (cookie.getName().equals("password")) {
                    password = cookie.getValue();
                }
            }
        }

        // 将用户名和密码添加到上下文中
        context.setVariable("username", username);
        context.setVariable("password", password);

        //doPost这里如果传入 “登录失败”的话
        if(req.getSession().getAttribute("login-failure") != null){
            context.setVariable("failure", true);
            req.getSession().removeAttribute("login-failure");
        }
        //已经登录成功 就不要跳转回登录界面了 直接跳转到首页 和登录成功重定向一样样的
        //缓存的问题 用生命周期clean来解决
        if(req.getSession().getAttribute("user") != null) {
            resp.sendRedirect("index");
            //return 表示不执行下面的方法了
            //return;
        }else{
            // 渲染 "login.html" 模板，并将结果写入 HTTP 响应流
            ThymeleafUtil.process("login.html",context,resp.getWriter());
            //context.removeVariable("failure");
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html; charset=UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        boolean rememberMe = req.getParameter("remenber-me") != null;
        //调用用户session验证的方法 auth
        if(service.auth(username,password,req.getSession()) == true){
            if (rememberMe) {
                // 创建Cookie,存储用户名和密码
                Cookie usernameCookie = new Cookie("username", username);
                Cookie passwordCookie = new Cookie("password", password);
                usernameCookie.setMaxAge(604800); // 设置Cookie有效期为7天
                passwordCookie.setMaxAge(604800);
                resp.addCookie(usernameCookie);
                resp.addCookie(passwordCookie);
            }
            //登录跳转成功
            resp.sendRedirect("index");
            //resp.getWriter().write("Login success");
        }else{

            //需要在 login界面显示 登录失败的红字
            req.getSession().setAttribute("login-failure",new Object());
            //如果登录失败 丢给doGet方法处理
            this.doGet(req, resp);
        }
        //        在doGet方法中,我们首先检查是否存在用户名和密码Cookie,如果存在,则将它们存储在username和password变量中
//        然后,我们将这些值添加到Thymeleaf的上下文中,以便在模板中使用它们
//        在doPost方法中,我们检查remenber-me参数是否存在。如果存在,则表示用户选择了"记住我",我们创建用户名和密码Cookie,并将它们添加到响应中
    }
}
