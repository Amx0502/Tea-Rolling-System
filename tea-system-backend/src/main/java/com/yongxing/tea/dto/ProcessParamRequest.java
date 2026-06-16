package com.yongxing.tea.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProcessParamRequest {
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
    private String remark;
    private List<StageRequest> stages;
}
