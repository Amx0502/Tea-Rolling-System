package com.yongxing.tea.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OptimizeRequest {
    private Integer categoryId;
    private Integer varietyId;
    private Integer equipmentId;
    private Integer originId;
    private String leafAge;
    private Integer teaWeight;
    private BigDecimal moistureContent;
    private Integer altitude; // 手动输入的海拔高度（米）
}
