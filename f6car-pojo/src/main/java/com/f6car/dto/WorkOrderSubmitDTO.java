package com.f6car.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WorkOrderSubmitDTO {
    private String plateNumber;
    private String ownerName;
    private String phone;
    private String vinCode;
    private String carModel;
    private BigDecimal mileage;
    private String remark;
    private BigDecimal totalAmount;
    /** 维保项目明细列表 */
    private List<MaintenanceItemDTO> items;
}
