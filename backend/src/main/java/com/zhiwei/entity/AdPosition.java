package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AdPosition {
    private Long id;
    private String code;
    private String name;
    private LocalDateTime createdAt;
}
