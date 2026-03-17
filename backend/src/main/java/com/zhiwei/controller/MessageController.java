package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Message;
import com.zhiwei.service.MessageService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    private Long userId(HttpServletRequest req) {
        return (Long) req.getAttribute("userId");
    }

    @GetMapping("/list")
    public Result<List<Message>> list(HttpServletRequest req,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.ok(messageService.listByToUser(userId(req), page, size));
    }

    @PostMapping("/send")
    public Result<Message> send(@RequestBody Map<String, Object> body, HttpServletRequest req) {
        Long toUserId = body.get("toUserId") instanceof Number ? ((Number) body.get("toUserId")).longValue() : Long.parseLong(String.valueOf(body.get("toUserId")));
        String content = (String) body.get("content");
        return Result.ok(messageService.send(userId(req), toUserId, content));
    }

    @PostMapping("/read")
    public Result<Void> read(@RequestBody Map<String, Long> body, HttpServletRequest req) {
        messageService.markRead(body.get("id"), userId(req));
        return Result.ok(null);
    }
}
