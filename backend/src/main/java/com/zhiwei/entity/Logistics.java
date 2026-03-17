package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Logistics {
    private Long id;
    private Long orderId;
    private String company;
    private String trackingNo;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
