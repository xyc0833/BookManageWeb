package com.book.filter;

import com.book.entity.User;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.io.Resources;

import java.io.IOException;
import java.util.logging.LogManager;

//@Slf4j
@WebFilter("/*")
public class MainFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        //开启日志 这个是写入到文件里面
//        LogManager manager = LogManager.getLogManager();
//        manager.readConfiguration(Resources.getResourceAsStream("logging.properties"));
//        log.info("12312312313");
//        log.info("是不是和日志的作用域有关？");

        String url = req.getRequestURL().toString();
        //浏览器请求静态资源的路径里面 必定会带static
        //如果你既不是请求的静态资源 也不是请求的登录资源的话
        if(!url.contains("/static/") && !url.endsWith("login")) {
            //从session中去 看有无user
            HttpSession session = req.getSession();
            User user = (User)session.getAttribute("user");
            if(user == null) {
                res.sendRedirect("login");
                //后续代码不执行
                return;
            }
        }
        //如果是正常的请求静态资源或者登录界面 就往过滤链丢 放行
        chain.doFilter(req, res);
    }
}


