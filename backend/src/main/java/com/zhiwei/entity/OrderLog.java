package com.zhiwei.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderLog {
    private Long id;
    private Long orderId;
    private String status;
    private String remark;
    private String operatorName;  // 处理人
    private LocalDateTime createdAt;
}

