package com.yongxing.tea.dto;

import lombok.Data;

@Data
public class StageRequest {
    private Integer stageNo;
    private String stageName;
    private Integer speedMin;
    private Integer speedMax;
    private Integer duration;
    private Integer pressure;
}
