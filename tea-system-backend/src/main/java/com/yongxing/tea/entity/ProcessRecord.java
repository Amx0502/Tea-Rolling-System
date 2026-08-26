package com.yongxing.tea.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProcessRecord {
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
    private String operator;
    private String actualStages;
    private Integer baseParameterId;
    private Integer baseAltitude;
    private Integer inputAltitude;
    private BigDecimal baseMoistureContent;
    private BigDecimal inputMoistureContent;
    private BigDecimal altitudeFactor;
    private BigDecimal moistureFactor;
    private String formulaVersion;
    private String remark;
    private LocalDateTime createdAt;

    private String categoryName;
    private String varietyName;
    private String equipmentModel;
    private String originName;

    // 解析后的阶段参数，不参与数据库映射
    private transient List<ProcessStage> stages;
}
