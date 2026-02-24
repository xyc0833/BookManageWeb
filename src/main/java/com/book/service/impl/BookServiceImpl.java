package com.book.service.impl;

import com.book.dao.BookMapper;
import com.book.dao.StudentMapper;
import com.book.entity.Book;
import com.book.entity.Borrow;
import com.book.entity.Student;
import com.book.service.BookService;
import com.book.utils.MybatisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSession;

import java.util.*;
import java.util.stream.Collectors;

//@Slf4j
public class BookServiceImpl implements BookService {

    @Override
    public List<Borrow> getBorrowList() {

        try (SqlSession sqlSession =  MybatisUtil.getSession()){
            BookMapper mapper =  sqlSession.getMapper(BookMapper.class);
            //log.info("123332132" + mapper.toString());
            return mapper.getBorrowList();
        }
    }
    @Override
    public void returnBook(String  id) {
        try (SqlSession sqlSession =  MybatisUtil.getSession()){
            BookMapper mapper =  sqlSession.getMapper(BookMapper.class);
            mapper.deleteBorrow(id);
        }
    }

//    @Override
//    //这边这个过滤是可以简单的放在Mapper里面的，那是最好的，直接进行一个联查过滤，写在这边是个为了提现一下这个service的作用
//    //但是如果借阅表特别庞大的话 开销是很大的
//    public List<Book> getActiveBookList() {
//        Set<Integer> set = new HashSet<>();
//        this.getBorrowList().forEach(borrow -> set.add(borrow.getId()));//储存被借了的书籍
//        try (SqlSession sqlSession =  MybatisUtil.getSession()){
//            BookMapper mapper =  sqlSession.getMapper(BookMapper.class);
//            return mapper.getBookList()
//                    .stream()
//                    .filter(book -> set.contains(book.getBid()))//不在被借阅列表的才通过
//                    .collect(Collectors.toList());
////添加借阅这边有点繁琐了
//        }
//    }
@Override
public List<Book> getActiveBookList() {
    Set<Integer> set = new HashSet<>();
    this.getBorrowList().forEach(borrow -> set.add(borrow.getBook_id())); // 储存被借了的书籍的ID
    try (SqlSession sqlSession = MybatisUtil.getSession()) {
        BookMapper mapper = sqlSession.getMapper(BookMapper.class);
        return mapper.getBookList()
                .stream()
                .filter(book -> !set.contains(book.getBid())) // 过滤掉被借阅的图书
                .collect(Collectors.toList());
    }
}

    //显示书籍列表
//    @Override
//    public Map<Book, Boolean> getBookList() {
//        //set这边太麻烦了 建数据库的时候就该考虑到这个问题 就不会有这么多的操作了
//        Set<Integer> set = new HashSet<>();
//        this.getBorrowList().forEach(borrow -> set.add(borrow.getBook_id())); // 储存被借了的书籍的ID
//        try (SqlSession sqlSession = MybatisUtil.getSession()) {
//            Map<Book, Boolean> map = new HashMap<>();
//            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
//            mapper.getBookList().forEach(book -> map.put(book, !set.contains(book.getBid())));
//            return map;
//        }
//    }
    @Override
    public Map<Book, Boolean> getBookList() {
        // 步骤1：收集所有已被借出的图书ID，存入Set集合
        Set<Integer> set = new HashSet<>();
        // 调用getBorrowList()获取所有借阅记录，遍历每一条借阅记录
        this.getBorrowList().forEach(borrow -> {
            // 提取借阅记录中的“图书ID”（book_id），存入Set集合
            set.add(borrow.getBook_id());
        });

        // 步骤2：查询所有图书，并匹配“是否被借出”状态
        try (SqlSession sqlSession = MybatisUtil.getSession()){
            // LinkedHashMap保证图书顺序和查询结果一致
            Map<Book, Boolean> map = new LinkedHashMap<>();
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            // 查询所有图书列表，遍历每一本图书
            mapper.getBookList().forEach(book -> {
                // 核心判断：当前图书的ID（bid）是否在“已借出图书ID集合”中
                // - 如果在：说明该图书已被借出，值为true
                // - 如果不在：说明该图书未被借出，值为false
                map.put(book, set.contains(book.getBid()));
            });
            return map;
        }
    }

    @Override
    public void deleteBook(int bid) {
        try (SqlSession sqlSession = MybatisUtil.getSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            mapper.deleteBook(bid);

        }
    }



    @Override
    public List<Student> getStudentList() {
        try (SqlSession sqlSession = MybatisUtil.getSession()) {
            StudentMapper mapper = sqlSession.getMapper(StudentMapper.class);
            return mapper.getStudentList();
        }
    }

    //这边最后再做一下判断，因为发起的请求不一定是符合规则的
    //但是这边可以强制的去提交一个错误的数据
    //这会破坏我们的体系，或者可以把数据库的bid改一下，加个索引Unicode
    @Override
    public void addBorrow(int sid, int bid) {

        try (SqlSession sqlSession = MybatisUtil.getSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
             mapper.addBorrow(sid, bid);

        }
    }

    @Override
    public void addBook(String title, String desc, double price) {
        try (SqlSession sqlSession = MybatisUtil.getSession()) {
            BookMapper mapper = sqlSession.getMapper(BookMapper.class);
            mapper.addBook(title, desc, price);
        }
}

}