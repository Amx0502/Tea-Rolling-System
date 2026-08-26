package com.yongxing.tea.dto;

import lombok.Data;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class OptimizeRequest {
    @NotNull(message = "请选择茶类")
    private Integer categoryId;
    @NotNull(message = "请选择品种")
    private Integer varietyId;
    private Integer equipmentId;
    private Integer originId;
    @NotBlank(message = "请选择叶龄")
    private String leafAge;
    @NotNull(message = "请输入投茶量")
    @Min(value = 1, message = "投茶量必须大于0kg")
    private Integer teaWeight;
    @NotNull(message = "请输入含水率")
    @DecimalMin(value = "0", message = "含水率不能小于0%")
    @DecimalMax(value = "100", message = "含水率不能大于100%")
    private BigDecimal moistureContent;
    @Min(value = 0, message = "海拔不能小于0m")
    @Max(value = 5000, message = "海拔不能大于5000m")
    private Integer altitude; // 手动输入的海拔高度（米）
}
