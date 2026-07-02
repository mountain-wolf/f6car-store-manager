package com.f6car.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 维保项目明细 DTO（前端传入的项目数据）
 */
@Data
public class MaintenanceItemDTO {
    /** 维保项目模板 ID（可选，NULL 表示自定义项目） */
    private Long itemId;
    /** 项目名称 */
    private String name;
    /** 单价 */
    private BigDecimal price;
    /** 数量 */
    private Integer qty;
}
