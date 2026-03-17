package com.zhiwei.service;

import com.zhiwei.entity.Message;
import com.zhiwei.mapper.MessageMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageService {

    private final MessageMapper messageMapper;
    private final SensitiveFilterService sensitiveFilterService;

    public MessageService(MessageMapper messageMapper, SensitiveFilterService sensitiveFilterService) {
        this.messageMapper = messageMapper;
        this.sensitiveFilterService = sensitiveFilterService;
    }

    public List<Message> listByToUser(Long toUserId, int page, int size) {
        int offset = (page - 1) * size;
        return messageMapper.selectByToUserId(toUserId, offset, size);
    }

    public Message send(Long fromUserId, Long toUserId, String content) {
        Message m = new Message();
        m.setFromUserId(fromUserId);
        m.setToUserId(toUserId);
        m.setContent(sensitiveFilterService.filter(content));
        m.setIsRead(0);
        messageMapper.insert(m);
        return m;
    }

    public void markRead(Long id, Long toUserId) {
        messageMapper.markRead(id, toUserId);
    }
}
