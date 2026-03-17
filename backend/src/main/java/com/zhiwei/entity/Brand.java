package com.zhiwei.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Brand {
    private Long id;
    private String name;
    private String logo;
    private Integer sort;
    private LocalDateTime createdAt;
}
