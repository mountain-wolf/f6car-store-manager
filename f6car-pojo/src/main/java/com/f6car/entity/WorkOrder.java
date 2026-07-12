package com.f6car.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrder {
    /**
     * 车单收款状态 1未收款 2挂账 3已收款
     */
    public static final Integer STATUS_UNPAID = 1;
    public static final Integer STATUS_CREDIT = 2;
    public static final Integer STATUS_PAID = 3;

    /**
     * 车单状态 0正常 1已删除
     */
    public static final Integer IS_NORMAL = 0;
    public static final Integer IS_DELETED = 1;

    private Long id;
    /** 所属门店 ID */
    private Long shopId;
    private String orderNo;
    private Long vehicleId;
    private BigDecimal totalAmount;
    private Integer status;
    private LocalDateTime payTime;
    private Integer payMethod;
    private String remark;
    private Integer isdeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
