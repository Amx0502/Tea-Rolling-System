package com.yongxing.tea.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TeaCategory {
    private Integer id;
    private String name;
    private String description;
    private String features;
    private String representatives;
    private String liquorColor;
    private String taste;
    private LocalDateTime createdAt;
    private List<TeaVariety> varieties;
}
