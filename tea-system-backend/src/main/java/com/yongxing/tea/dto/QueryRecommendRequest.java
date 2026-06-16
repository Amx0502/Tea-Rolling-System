package com.yongxing.tea.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class QueryRecommendRequest {
    private Integer categoryId;
    private Integer varietyId;
    private Integer equipmentId;
    private Integer originId;
    private String leafAge;
    private LocalDate processDate;
}
