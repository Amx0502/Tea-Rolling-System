package com.yongxing.tea.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Origin {
    private Integer id;
    private String originId;
    private String name;
    private String region;
    private Integer altitude;
    private String description;
    private LocalDateTime createdAt;
}
