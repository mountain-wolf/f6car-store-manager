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
public class Vehicle {
    private Long id;
    /** 所属门店 ID */
    private Long shopId;
    private String plateNumber;
    private String ownerName;
    private String phone;
    private String vinCode;
    private String carModel;
    private BigDecimal mileage;
    private String remark;
    private Integer isdeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
