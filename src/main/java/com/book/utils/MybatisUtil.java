package com.book.utils;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;

/**
 * MyBatis 核心工具类
 * 作用：封装 SqlSessionFactory 的初始化和 SqlSession 的获取逻辑，提供全局统一的数据库会话获取方式
 * 设计特点：
 * 1. 静态初始化 SqlSessionFactory，保证整个应用生命周期内只创建一次，节省资源
 * 2. 封装 SqlSession 获取方法，简化业务层调用
 */
public class MybatisUtil {

    // 全局唯一的 SqlSessionFactory 实例（MyBatis 核心工厂，用于创建 SqlSession 数据库会话）
    private static SqlSessionFactory factory;

    // 静态代码块：类加载时执行，仅初始化一次 SqlSessionFactory
    static {
        try {
            // 1. 通过 MyBatis 提供的 Resources 工具类读取 classpath 下的 mybatis-config.xml 配置文件
            // 2. 使用 SqlSessionFactoryBuilder 构建器创建 SqlSessionFactory 工厂实例
            factory = new SqlSessionFactoryBuilder().build(Resources.getResourceAsReader("mybatis-config.xml"));
        } catch (IOException e) {
            // 捕获配置文件读取失败异常（如文件路径错误、文件不存在）
            e.printStackTrace();
        }
    }

    /**
     * 获取 MyBatis 的 SqlSession 数据库会话对象
     * SqlSession 是 MyBatis 操作数据库的核心对象，封装了执行 SQL、提交/回滚事务等方法
     * @return SqlSession 实例（自动提交事务模式）
     */
    public static SqlSession getSession() {
        // openSession(true)：设置为自动提交事务（无需手动调用 commit()）
        // 若传入 false，则需要手动调用 sqlSession.commit() 提交事务，默认值为 false
        return factory.openSession(true);
    }
}