package com.yongxing.tea.dto;

import com.yongxing.tea.entity.ProcessParameter;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OptimizeResponse {
    private Integer baseParameterId;
    private int recommendationScore;
    private ProcessParameter original;
    private ProcessParameter optimized;
    private double altitudeFactor;
    private double moistureFactor;
    private int baseAltitude;
    private int inputAltitude;
    private BigDecimal baseMoistureContent;
    private BigDecimal inputMoistureContent;
    private String formulaVersion;
    private List<String> adjustmentNotes;
}
