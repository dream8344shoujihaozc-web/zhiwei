package com.zhiwei.controller;

import com.zhiwei.common.Result;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final long MAX_SIZE = 5L * 1024 * 1024; // 5MB

    private Path uploadDir() {
        // 运行目录通常为 backend/，图片保存到 backend/uploads/
        return Paths.get(System.getProperty("user.dir"), "uploads");
    }

    private static String safeExt(String originalFilename) {
        if (originalFilename == null) return "";
        int idx = originalFilename.lastIndexOf('.');
        if (idx < 0) return "";
        String ext = originalFilename.substring(idx).toLowerCase();
        if (ext.length() > 10) return "";
        if (!(ext.equals(".png") || ext.equals(".jpg") || ext.equals(".jpeg") || ext.equals(".gif") || ext.equals(".webp"))) return "";
        return ext;
    }

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest req) throws IOException {
        String role = (String) req.getAttribute("role");
        if (!"admin".equals(role) && !"merchant".equals(role)) {
            return Result.fail("无权限");
        }
        if (file == null || file.isEmpty()) return Result.fail("请选择图片");
        if (file.getSize() > MAX_SIZE) return Result.fail("图片不能超过5MB");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) return Result.fail("仅支持图片文件");

        Path dir = uploadDir();
        Files.createDirectories(dir);

        String ext = safeExt(file.getOriginalFilename());
        if (ext.isEmpty()) {
            // 尝试从 content-type 推断
            if ("image/png".equalsIgnoreCase(contentType)) ext = ".png";
            else if ("image/jpeg".equalsIgnoreCase(contentType)) ext = ".jpg";
            else if ("image/gif".equalsIgnoreCase(contentType)) ext = ".gif";
            else if ("image/webp".equalsIgnoreCase(contentType)) ext = ".webp";
        }
        if (ext.isEmpty()) return Result.fail("不支持的图片格式");

        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dir.resolve(filename).normalize();
        if (!target.startsWith(dir)) return Result.fail("非法文件名");

        Files.copy(file.getInputStream(), target);

        Map<String, Object> data = new HashMap<>();
        data.put("url", "/api/upload/file/" + filename);
        return Result.ok(data);
    }

    @GetMapping("/file/{filename:.+}")
    public ResponseEntity<Resource> file(@PathVariable String filename) throws MalformedURLException {
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\\\")) {
            return ResponseEntity.badRequest().build();
        }
        Path filePath = uploadDir().resolve(filename).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = null;
        try {
            contentType = Files.probeContentType(filePath);
        } catch (Exception ignored) {}
        if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}

