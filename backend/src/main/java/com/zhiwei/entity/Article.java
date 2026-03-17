package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Article {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String cover;
    private Long authorId;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
