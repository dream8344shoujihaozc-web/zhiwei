package com.zhiwei.mapper;

import com.zhiwei.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    int insert(User user);

    User selectById(Long id);

    User selectByUsername(String username);

    int updateById(User user);

    List<User> selectList(@Param("keyword") String keyword, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    long countList(@Param("keyword") String keyword, @Param("status") Integer status);

    int deleteById(Long id);
}
