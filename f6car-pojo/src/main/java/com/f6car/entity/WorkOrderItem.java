package com.f6car.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单-维保项目明细表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("work_order_item")
public class WorkOrderItem {
    private Long id;

    /** 关联工单 ID */
    @TableField("order_id")
    private Long orderId;

    /** 关联维保项目 ID（NULL 表示自定义项目） */
    private Long itemId;

    /** 项目名称 */
    @TableField("item_name")
    private String itemName;

    /** 单价 */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /** 数量 */
    private Integer quantity;

    /** 小计金额 */
    private BigDecimal subtotal;

    /** 排序号 */
    private Integer sort;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
