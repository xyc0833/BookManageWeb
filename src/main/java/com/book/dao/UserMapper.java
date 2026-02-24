package com.book.dao;

import com.book.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

//DAO 是 Data Access Object 的缩写，中文译作「数据访问对象」。

public interface UserMapper {
    @Select("select * from admin where username = #{username} and password = #{password}")
    User getUser(@Param("username")String username, @Param("password")String password);


}
