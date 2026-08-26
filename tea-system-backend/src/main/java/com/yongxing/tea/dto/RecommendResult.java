package com.yongxing.tea.dto;

import com.yongxing.tea.entity.ProcessParameter;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 可解释的标准工艺推荐结果。
 */
@Data
public class RecommendResult {
    private ProcessParameter parameter;
    private int totalScore;
    private Map<String, Integer> dimensionScores = new LinkedHashMap<>();
    private List<String> matchReasons;
    private Long dateDistanceDays;
}
