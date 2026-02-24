package com.book.service.impl;

import com.book.dao.UserMapper;
import com.book.entity.User;
import com.book.service.UserService;
import com.book.utils.MybatisUtil;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;

import jakarta.servlet.http.HttpSession;

// 用户业务层实现类：实现 UserService 接口，处理用户登录认证的核心业务逻辑
@Slf4j
public class UserServiceImpl implements UserService {
    // 实现接口中定义的登录认证方法
    // 参数说明：
    // username：前端传入的登录用户名
    // password：前端传入的登录密码
    // session：HttpSession 对象，用于存储登录状态
    @Override
    public boolean auth(String username, String password, HttpSession session) {
        log.info("测试 表示调用了 auth方法");
        // 1. 尝试获取 MyBatis 的 SqlSession（数据库会话）
        // try-with-resources 语法：自动关闭 SqlSession，避免资源泄漏
        try (SqlSession sqlSession =  MybatisUtil.getSession()){
            // 2. 获取 UserMapper 接口的代理对象（MyBatis 动态代理，无需手动实现接口）
            UserMapper mapper =  sqlSession.getMapper(UserMapper.class);

            // 3. 调用 Mapper 方法，根据用户名和密码查询数据库中的用户信息
            User user = mapper.getUser(username,password);

            // 4. 校验查询结果：若用户为 null，说明账号/密码错误，返回 false
            if(user == null) return false;

            // 5. 若用户存在，将用户信息存入 Session（标记用户已登录，后续请求可通过 Session 获取用户信息）
            session.setAttribute("user",user);

            // 6. 认证成功，返回 true
            return true;
        }
        // 注：若发生数据库异常，try-with-resources 会自动关闭 SqlSession，异常会向上抛出（可根据需求添加异常处理）
    }
}