package com.f6car.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 开卡 / 编辑卡 DTO
 */
@Data
public class MemberCardDTO {
    /** 卡名称 */
    @NotBlank(message = "卡名称不能为空")
    private String cardName;
    /** 卡类型 1计次卡 2年卡 3储值卡 */
    @NotNull(message = "卡类型不能为空")
    private Integer cardType;
    /** 车主姓名 */
    private String ownerName;
    /** 手机号 */
    private String phone;
    /** 车牌号 */
    private String plateNumber;
    /** 计次卡总次数（计次卡必填） */
    @Min(value = 1, message = "总次数至少为1")
    private Integer totalTimes;
    /** 年卡有效期截止日（年卡必填） */
    private LocalDate expireDate;
    /** 储值卡初始余额（储值卡必填） */
    @Min(value = 0, message = "初始余额不能为负数")
    private BigDecimal balance;
    /** 备注 */
    private String remark;
}
