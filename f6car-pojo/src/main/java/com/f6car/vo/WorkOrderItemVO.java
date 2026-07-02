package com.f6car.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 工单维保项目明细 VO
 */
@Data
public class WorkOrderItemVO {
    private Long id;
    /** 关联维保项目 ID */
    private Long itemId;
    /** 项目名称 */
    private String itemName;
    /** 单价 */
    private BigDecimal unitPrice;
    /** 数量 */
    private Integer quantity;
    /** 小计金额 */
    private BigDecimal subtotal;
    /** 排序号 */
    private Integer sort;
}
