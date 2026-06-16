package com.yongxing.tea.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Equipment {
    private Integer id;
    private String equipmentId;
    private String model;
    private String name;
    private String specification;
    private String status;
    private LocalDate purchaseDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
