package com.yongxing.tea.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TeaVariety {
    private Integer id;
    private Integer categoryId;
    private String name;
    private String leafType;
    private String description;
    private LocalDateTime createdAt;
}
