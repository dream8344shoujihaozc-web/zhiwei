package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Promotion {
    private Long id;
    private Long merchantId;
    private String name;
    private String type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createdAt;
}
