package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DiyTemplate {
    private Long id;
    private String name;
    private Integer sort;
    private LocalDateTime createdAt;
}
