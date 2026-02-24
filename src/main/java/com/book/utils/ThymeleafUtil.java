package com.book.utils;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.IContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.io.Writer;

/**
 * Thymeleaf 模板引擎工具类
 * 作用：封装 Thymeleaf 模板引擎的初始化和模板渲染逻辑，提供统一的模板处理方法
 * 特点：静态初始化，全局唯一的 TemplateEngine 实例，避免重复创建引擎造成资源浪费
 */
public class ThymeleafUtil {
    // 全局唯一的 Thymeleaf 模板引擎实例（核心对象，负责解析和渲染模板）
    private static final TemplateEngine engine;

    // 静态代码块：类加载时执行，只初始化一次 TemplateEngine
    static  {
        // 创建 TemplateEngine 实例（Thymeleaf 的核心引擎）
        engine = new TemplateEngine();

        // 创建类加载器模板解析器（用于从项目的 classpath 下加载模板文件，如 resources 目录）
        ClassLoaderTemplateResolver r = new ClassLoaderTemplateResolver();

        // 设置模板文件的字符编码为 UTF-8，避免中文乱码
        r.setCharacterEncoding("UTF-8");

        // 将模板解析器绑定到模板引擎，引擎通过该解析器找到并读取模板文件
        engine.setTemplateResolver(r);
    }

    /**
     * 渲染 Thymeleaf 模板并将结果写入指定的 Writer 输出流
     * @param template 模板名称（如 "index.html"，对应 classpath 下的模板文件路径）
     * @param context 模板上下文（存放模板需要的变量数据，如用户信息、列表数据等）
     * @param writer 输出流（用于接收模板渲染后的内容，可输出到网页、文件、响应流等）
     */
    public static void process(String template, IContext context, Writer writer) {
        // 核心方法：引擎根据模板名称、上下文数据渲染模板，并将结果写入 Writer
        engine.process(template, context, writer);
    }
}