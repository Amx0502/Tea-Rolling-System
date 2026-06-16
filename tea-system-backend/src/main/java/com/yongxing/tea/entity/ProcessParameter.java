package com.yongxing.tea.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProcessParameter {
    private Integer id;
    private Integer categoryId;
    private Integer varietyId;
    private Integer equipmentId;
    private Integer originId;
    private String teaGrade;
    private String leafAge;
    private Integer teaWeight;
    private BigDecimal moistureContent;
    private LocalDate processDate;
    private Integer stageCount;
    private Integer totalDuration;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String categoryName;
    private String varietyName;
    private String equipmentModel;
    private String originName;
    private List<ProcessStage> stages;
}
