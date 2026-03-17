package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
public class AdminSystemConfigController {

    private final SystemConfigService systemConfigService;

    public AdminSystemConfigController(SystemConfigService systemConfigService) {
        this.systemConfigService = systemConfigService;
    }

    @GetMapping("/get")
    public Result<String> get(@RequestParam String key, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        return Result.ok(systemConfigService.get(key));
    }

    @PostMapping("/set")
    public Result<Void> set(@RequestBody Map<String, String> body, HttpServletRequest req) {
        if (!"admin".equals(req.getAttribute("role"))) return Result.fail("无权限");
        systemConfigService.set(body.get("key"), body.get("value"));
        return Result.ok(null);
    }
}
