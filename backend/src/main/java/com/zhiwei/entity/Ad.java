package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Ad {
    private Long id;
    private Long positionId;
    private String title;
    private String image;
    private String link;
    private Integer sort;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
}
