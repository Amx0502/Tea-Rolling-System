package com.yongxing.tea.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class StageRequest {
    @NotNull(message = "阶段序号不能为空")
    @Min(value = 1, message = "阶段序号必须从1开始")
    private Integer stageNo;
    @NotBlank(message = "阶段名称不能为空")
    @Size(max = 50, message = "阶段名称不能超过50个字符")
    private String stageName;
    @NotNull(message = "最低转速不能为空")
    @Min(value = 0, message = "最低转速不能小于0")
    private Integer speedMin;
    @NotNull(message = "最高转速不能为空")
    @Min(value = 0, message = "最高转速不能小于0")
    private Integer speedMax;
    @NotNull(message = "阶段时长不能为空")
    @Min(value = 1, message = "阶段时长必须大于0分钟")
    private Integer duration;
    @NotNull(message = "压力不能为空")
    @Min(value = 0, message = "压力不能小于0N")
    private Integer pressure;
}
