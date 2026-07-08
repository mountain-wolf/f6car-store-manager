package com.f6car.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class WorkOrderSubmitDTO {
    @NotBlank(message = "车牌号不能为空")
    private String plateNumber;
    @NotBlank(message = "车主姓名不能为空")
    private String ownerName;
    @NotBlank(message = "手机号不能为空")
    private String phone;
    private String vinCode;
    private String carModel;
    private BigDecimal mileage;
    private String remark;
    @NotNull(message = "工单总金额不能为空")
    private BigDecimal totalAmount;
    /** 维保项目明细列表 */
    @Valid
    @NotEmpty(message = "维保项目明细不能为空")
    private List<MaintenanceItemDTO> items;
}
