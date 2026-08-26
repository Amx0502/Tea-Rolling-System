package com.yongxing.tea.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class ProcessParamRequest {
    private Integer id;
    @NotNull(message = "请选择茶类")
    private Integer categoryId;
    @NotNull(message = "请选择品种")
    private Integer varietyId;
    @NotNull(message = "请选择设备")
    private Integer equipmentId;
    private Integer originId;
    private String teaGrade;
    @NotBlank(message = "请选择叶龄")
    private String leafAge;
    @NotNull(message = "请输入投茶量")
    @Min(value = 1, message = "投茶量必须大于0kg")
    private Integer teaWeight;
    @NotNull(message = "请输入含水率")
    @DecimalMin(value = "0", message = "含水率不能小于0%")
    @DecimalMax(value = "100", message = "含水率不能大于100%")
    private BigDecimal moistureContent;
    private LocalDate processDate;
    private String remark;
    @Valid
    @Size(min = 1, max = 5, message = "揉捻阶段数量必须为1到5个")
    private List<StageRequest> stages;
}
