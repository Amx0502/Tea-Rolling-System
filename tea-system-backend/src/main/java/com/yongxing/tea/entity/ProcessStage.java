package com.yongxing.tea.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProcessStage {
    private Integer id;
    private Integer parameterId;
    private Integer stageNo;
    private String stageName;
    private Integer speedMin;
    private Integer speedMax;
    private Integer duration;
    private Integer pressure;
    private LocalDateTime createdAt;
}
