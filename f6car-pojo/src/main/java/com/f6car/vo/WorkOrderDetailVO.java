package com.f6car.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单详情 VO（含车辆信息 + 维保项目明细）
 */
@Data
public class WorkOrderDetailVO {
    private Long id;
    private String orderNo;
    private String plateNumber;
    private String ownerName;
    private String phone;
    private String vinCode;
    private String carModel;
    private BigDecimal mileage;
    /** 收款状态：1未收款 2挂账 3已收款 */
    private Integer status;
    private BigDecimal totalAmount;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    /** 维保项目明细列表 */
    private List<WorkOrderItemVO> items;
}
