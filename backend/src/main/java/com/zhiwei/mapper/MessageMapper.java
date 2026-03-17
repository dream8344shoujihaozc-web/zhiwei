package com.zhiwei.mapper;

import com.zhiwei.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MessageMapper {

    int insert(Message m);

    List<Message> selectByToUserId(@Param("toUserId") Long toUserId, @Param("offset") int offset, @Param("limit") int limit);

    int markRead(@Param("id") Long id, @Param("toUserId") Long toUserId);
}
