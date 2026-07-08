package com.f6car.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 维保项目明细 DTO（前端传入的项目数据）
 */
@Data
public class MaintenanceItemDTO {
    /** 维保项目模板 ID（可选，NULL 表示自定义项目） */
    private Long itemId;
    /** 项目名称 */
    @NotBlank(message = "项目名称不能为空")
    private String name;
    /** 单价 */
    @NotNull(message = "项目单价不能为空")
    private BigDecimal price;
    /** 数量 */
    @NotNull(message = "项目数量不能为空")
    @Min(value = 1, message = "项目数量至少为1")
    private Integer qty;
}
