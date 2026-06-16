package com.yongxing.tea.dto;

import com.yongxing.tea.entity.ProcessParameter;
import lombok.Data;

@Data
public class OptimizeResponse {
    private ProcessParameter original;
    private ProcessParameter optimized;
    private double altitudeFactor;
    private double moistureFactor;
}
